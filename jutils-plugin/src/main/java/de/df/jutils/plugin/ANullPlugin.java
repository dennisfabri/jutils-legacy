package de.df.jutils.plugin;

public class ANullPlugin extends APlugin {

    private static final PanelInfo[] NO_PANELS = new PanelInfo[0];
    private static final MenuInfo[] NO_MENUES = new MenuInfo[0];
    private static final ButtonInfo[] NO_BUTTONS = new ButtonInfo[0];
    private static final ActionInfo[] NO_ACTIONS = new ActionInfo[0];

    @Override
    public MenuInfo[] getMenues() {
        return NO_MENUES;
    }

    @Override
    public PanelInfo[] getPanelInfos() {
        return NO_PANELS;
    }

    @Override
    public ButtonInfo[] getQuickButtons() {
        return NO_BUTTONS;
    }

    @Override
    public ActionInfo[] getActions() {
        return NO_ACTIONS;
    }

    @Override
    public void dataUpdated(UpdateEvent due) {
        // Null-Implementation for convenience
    }
}
