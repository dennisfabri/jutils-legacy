package de.df.jutils.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

@Timeout(60)
class FileLockTest {

    private static final String NAME = "competition";

    @TempDir
    Path directory;

    private String previousTmpdir;
    private final List<FileLock> locks = new ArrayList<>();
    private final List<Process> processes = new ArrayList<>();

    @BeforeEach
    void redirectTmpdir() {
        previousTmpdir = System.setProperty("java.io.tmpdir", directory.toString());
    }

    @AfterEach
    void cleanUp() throws InterruptedException {
        locks.forEach(FileLock::unlock);
        for (Process process : processes) {
            process.destroyForcibly().waitFor();
        }
        System.setProperty("java.io.tmpdir", previousTmpdir);
    }

    private FileLock fileLock() {
        FileLock lock = new FileLock(NAME);
        locks.add(lock);
        return lock;
    }

    private Path lockFile() {
        return directory.resolve(NAME + ".lock");
    }

    private Process startHolder(String expectedOutcome) throws IOException {
        Process process = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Djava.io.tmpdir=" + directory, "-cp", System.getProperty("java.class.path"),
                FileLockHolder.class.getName(), NAME).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        processes.add(process);
        assertEquals(expectedOutcome, process.inputReader().readLine());
        return process;
    }

    @Test
    void aSecondLockInTheSameProgramIsRefused() {
        assertTrue(fileLock().lock());

        assertFalse(fileLock().lock());
    }

    @Test
    void theOutcomeTellsALockHeldInTheSameProgram() {
        assertEquals(FileLock.Outcome.LOCKED, fileLock().tryLock());

        assertEquals(FileLock.Outcome.HELD_ELSEWHERE, fileLock().tryLock());
    }

    @Test
    void theOutcomeTellsALockHeldByAnotherProcess() throws IOException {
        startHolder(FileLockHolder.LOCKED);

        assertEquals(FileLock.Outcome.HELD_ELSEWHERE, fileLock().tryLock());
    }

    @Test
    void aLockFileThatCannotBeCreatedIsNotReportedAsHeld() {
        System.setProperty("java.io.tmpdir", directory.resolve("missing").toString());
        FileLock lock = fileLock();

        assertEquals(FileLock.Outcome.UNAVAILABLE, lock.tryLock());
        assertFalse(lock.lock());
    }

    @Test
    void lockingAgainWhileHoldingSucceeds() {
        FileLock lock = fileLock();
        assertTrue(lock.lock());

        assertTrue(lock.lock());
    }

    @Test
    void afterUnlockTheLockCanBeTakenAgain() {
        FileLock first = fileLock();
        assertTrue(first.lock());
        first.unlock();

        assertFalse(Files.exists(lockFile()));
        assertTrue(fileLock().lock());
    }

    @Test
    void unlockingARefusedLockKeepsTheHeldOne() throws IOException {
        assertTrue(fileLock().lock());
        FileLock refused = fileLock();
        refused.lock();

        refused.unlock();

        startHolder(FileLockHolder.REFUSED);
    }

    @Test
    void anotherProcessIsRefusedAlsoAfterASecondAttemptInThisProgram() throws IOException {
        assertTrue(fileLock().lock());
        fileLock().lock();

        startHolder(FileLockHolder.REFUSED);
    }

    @Test
    void aLockHeldByAnotherProcessIsRefusedUntilItUnlocks() throws IOException {
        Process holder = startHolder(FileLockHolder.LOCKED);

        assertFalse(fileLock().lock());
        assertTrue(Files.exists(lockFile()));

        unlock(holder);
        assertTrue(fileLock().lock());
    }

    @Test
    void theFileLeftBehindByAKilledProcessBlocksNothing() throws Exception {
        Process holder = startHolder(FileLockHolder.LOCKED);
        holder.destroyForcibly().waitFor();

        assertTrue(Files.exists(lockFile()));
        assertTrue(fileLock().lock());
    }

    @Test
    void aProcessThatUnlockedLeavesTheNextHoldersFileAloneWhenItExits() throws Exception {
        Process previous = startHolder(FileLockHolder.LOCKED);
        unlock(previous);
        assertTrue(fileLock().lock());

        previous.getOutputStream().close();
        assertTrue(previous.waitFor(30, TimeUnit.SECONDS));

        assertTrue(Files.exists(lockFile()));
    }

    @Test
    void aLockFileIsLockedWhereverItLies() throws IOException {
        Path file = Files.createDirectory(directory.resolve("project")).resolve("a.lock");
        FileLock lock = new FileLock(file);
        locks.add(lock);

        assertTrue(lock.acquire());

        assertTrue(Files.exists(file));
        lock.unlock();
        assertFalse(Files.exists(file));
    }

    @Test
    void anotherSpellingOfAHeldLockFileIsRefusedAndKeepsTheLock() throws IOException {
        assertTrue(fileLock().lock());
        Path other = Files.createDirectory(directory.resolve("sub")).resolve("..").resolve(NAME + ".lock");

        assertFalse(new FileLock(other).acquire());
        assertTrue(new FileLock(other).isHeld());

        startHolder(FileLockHolder.REFUSED);
    }

    @Test
    void acquiringTellsWhyTheLockFileCannotBeCreated() {
        FileLock lock = new FileLock(directory.resolve("missing").resolve("a.lock"));

        assertThrows(NoSuchFileException.class, lock::acquire);
        assertFalse(lock.isHeld());
    }

    @Test
    void checkingAFreeLockLeavesItFree() throws IOException {
        Files.createFile(lockFile());

        assertFalse(fileLock().isHeld());

        startHolder(FileLockHolder.LOCKED);
    }

    @Test
    void checkingTheOwnLockKeepsIt() throws IOException {
        FileLock lock = fileLock();
        assertTrue(lock.lock());

        assertTrue(lock.isHeld());
        assertTrue(fileLock().isHeld());

        startHolder(FileLockHolder.REFUSED);
    }

    @Test
    void checkingALockSeesAnotherProcessUntilItUnlocks() throws IOException {
        Process holder = startHolder(FileLockHolder.LOCKED);
        assertTrue(fileLock().isHeld());

        unlock(holder);
        assertFalse(fileLock().isHeld());
    }

    private static void unlock(Process holder) throws IOException {
        OutputStream commands = holder.getOutputStream();
        commands.write('u');
        commands.flush();
        BufferedReader output = holder.inputReader();
        assertEquals(FileLockHolder.UNLOCKED, output.readLine());
    }
}
