package ui;

/**
 * Small navigation callback abstraction for Dashboard UI actions.
 */
@FunctionalInterface
public interface DashboardNavigation {
    /**
     * Navigate to a named card (see MainFrame CARD_* constants).
     */
    void navigate(String cardName);
}

