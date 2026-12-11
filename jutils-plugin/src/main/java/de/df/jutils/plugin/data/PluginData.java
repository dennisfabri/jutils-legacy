package de.df.jutils.plugin.data;

import java.util.Collection;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Map;

import org.xml.sax.helpers.DefaultHandler;

import de.df.jutils.plugin.IFeature;
import de.df.jutils.plugin.io.Dependency;

public class PluginData extends DefaultHandler {

    private Map<String, Dependency> dependencies;
    private String name;
    private String description;
    private String classname;
    private String id;
    private IFeature api;
    private String uid;

    public PluginData() {
        super();
        dependencies = new Hashtable<>();
    }

    public void addDependency(Dependency dependency) {
        dependencies.put(dependency.getPluginname(), dependency);
    }

    public Dependency[] getDependencies() {
        return dependencies.values().toArray(new Dependency[dependencies.values().size()]);
    }

    public boolean dependsOn(String pluginname) {
        return dependencies.get(pluginname) != null;
    }

    public void setName(String pluginname) {
        this.name = pluginname;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String plugindescription) {
        this.description = plugindescription;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name: \"");
        sb.append(name);
        sb.append("\" Description: \"");
        sb.append(description);
        sb.append("\"");
        Collection<Dependency> c = dependencies.values();
        if (c.size() > 0) {
            sb.append(" Dependencies: \"");
            Iterator<Dependency> i = c.iterator();
            sb.append(i.next().toString());
            sb.append("\"");
            while (i.hasNext()) {
                sb.append(", \"");
                sb.append(i.next());
                sb.append("\"");
            }
        } else {
            sb.append(" (This plugin has no dependencies)");
        }
        return sb.toString();
    }

    public String getClassname() {
        return classname;
    }

    public void setClassname(String source) {
        this.classname = source;
    }

    public String getId() {
        return id;
    }

    public void setId(String pluginid) {
        this.id = pluginid;
    }

    public IFeature getPlugin() {
        return api;
    }

    public void setPlugin(IFeature feature) {
        this.api = feature;
    }

    public String getUID() {
        return uid;
    }

    public void setUID(String pluginuid) {
        this.uid = pluginuid;
    }

    public void removeDependency(String pluginname) {
        Dependency dep = dependencies.get(pluginname);
        if (dep.isOptional()) {
            dependencies.remove(pluginname);
        } else {
            throw new IllegalArgumentException("The plugin is not optional and therefore cannot be removed.");
        }
    }
}
