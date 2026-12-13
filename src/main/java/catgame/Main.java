package catgame;

import catgame.model.GameState;
import catgame.ui.GameWindow;
import catgame.ui.MainMenu;
import javafx.application.Application;
import javafx.stage.Stage;

/** Точка входа в игру. Запускает главное меню, затем игровое окно. */
public class Main extends Application {
    private Stage primaryStage;
    private MainMenu currentMenu;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("МяуДом");
        showMenu();
    }

    private void showMenu() {
        currentMenu = new MainMenu(this::launchGame, () -> primaryStage.close());
        currentMenu.show(primaryStage);
    }

    private void launchGame() {
        GameState gs = currentMenu.getGameState();
        GameWindow game = new GameWindow(gs, this::showMenu);
        game.show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}