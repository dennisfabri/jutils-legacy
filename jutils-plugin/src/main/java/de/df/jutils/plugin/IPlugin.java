package de.df.jutils.plugin;

public interface IPlugin extends IFeature {

    PanelInfo[] getPanelInfos();

    MenuInfo[] getMenues();

    ButtonInfo[] getQuickButtons();

    ActionInfo[] getActions();
}
