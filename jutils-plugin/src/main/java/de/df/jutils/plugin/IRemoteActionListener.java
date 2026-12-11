package de.df.jutils.plugin;

public interface IRemoteActionListener {

    /**
     * Signals the appearance of a remote action.
     * 
     * @return true if consumed
     */
    boolean remoteAction(RemoteAction ra);

    /**
     * Signals that a remote action has been consumed.
     */
    void consumedRemoteAction(RemoteAction ra);
}
