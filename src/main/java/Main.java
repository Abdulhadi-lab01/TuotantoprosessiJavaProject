//import view.SimulatorGUI;

/* to install JavaFX (adapted from https://openjfx.io/openjfx-docs/):
 *	- Open Module Settings
 * 		- Libraries, add
 *			- from Maven openjfx.javafx.fxml:19.0.2 (this includes all necessary other JavaFX libraries)
 *	- Run Configuration Edit
 *		- Modify Options/Add VM options
 *			- --module-path "lib" --add-modules javafx.controls,javafx.fxml
 */

import controller.MainController;
import model.dao.StatisticsDao;
import model.datasource.DatabaseInitializer;
import model.simulation.ProcessEngine;
import model.simulation.Trace;
import model.statistics.SimulationStats;

public class Main { // Simulator using Java FX
    public static void main(String[] args) throws InterruptedException {

        Trace.setTraceLevel(Trace.Level.INFO);

        // 1. Создаём контроллер и движок
        MainController mc = new MainController();
        ProcessEngine engine = ProcessEngine.getInstance(mc);

        // 2. Инициализация БД
        StatisticsDao statDao = new StatisticsDao();
        DatabaseInitializer.initialize();
        System.out.println("Application started.");

        // 3. Настройки симуляции
        engine.setSimulationTime(10000);

        // 4. Запуск симуляции в отдельном потоке
        engine.start();
        /*Thread.sleep(2000);
        engine.pauseSimulation();
        Thread.sleep(2000);
        engine.resumeSimulation();
        Thread.sleep(2000);
        engine.stopSimulation();*/

        // 5. Ждём завершения симуляции
        engine.waitUntilFinished();

        // 6. Сохраняем статистику
        SimulationStats stats = new SimulationStats(engine);
        statDao.save(stats);

        // 7. Завершаем работу с БД
        model.datasource.DatabaseConnection.terminate();
    }
}
