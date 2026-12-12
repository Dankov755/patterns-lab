import java.util.ArrayList;
import java.util.List;

public class ObserverAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {
        TrackSection section = new TrackSection("Перегон А-Б (102 км)");
        TrackLog log = new TrackLog();
        RepairCrew crew = new RepairCrew();
        Dispatcher dispatcher = new Dispatcher();

        section.addListener(log);
        section.addListener(crew);
        section.addListener(dispatcher);

        System.out.println("--- Событие: обнаружен дефект ---");
        section.defectDetected("Поперечная трещина");
        
        check("Журнал получил ровно одну запись", log.getRecords().size() == 1);
        check("Все подписчики получили событие", crew.getCallCount() == 1 && dispatcher.getNotifyCount() == 1);

        System.out.println("\n--- Отписка диспетчера ---");
        section.removeListener(dispatcher);
        section.defectDetected("Износ рельса");
        
        check("Журнал получил вторую запись", log.getRecords().size() == 2);
        check("Диспетчер отписан и не получает события", dispatcher.getNotifyCount() == 1);

        System.out.println("\n--- Добавление 4-го наблюдателя (АСУ) ---");
        ASUSystem asu = new ASUSystem();
        section.addListener(asu);
        section.defectDetected("Скол");
        
        check("АСУ получила событие без правки класса TrackSection", asu.getUpdateCount() == 1);

        verifyNoFailures();
        System.out.println("\nВсе проверки пройдены.");
    }

    static void verifyNoFailures() {
        if (failedChecks > 0) {
            throw new AssertionError("Не пройдено проверок: " + failedChecks);
        }
    }

    static void check(String checkName, boolean passed) {
        System.out.println((passed ? "[OK]   " : "[FAIL] ") + checkName);
        if (!passed) failedChecks++;
    }
}

interface DefectListener {
    void onDefectDetected(String sectionName, String defectType);
}

class TrackSection {
    private final String name;
    private final List<DefectListener> listeners = new ArrayList<>();

    public TrackSection(String name) { this.name = name; }
    public void addListener(DefectListener listener) { listeners.add(listener); }
    public void removeListener(DefectListener listener) { listeners.remove(listener); }

    public void defectDetected(String defectType) {
        System.out.println("[Событие] Участок " + name + ": обнаружен " + defectType);
        for (DefectListener listener : listeners) {
            listener.onDefectDetected(name, defectType);
        }
    }
}

class TrackLog implements DefectListener {
    private final List<String> records = new ArrayList<>();
    public void onDefectDetected(String section, String defectType) {
        records.add(defectType);
        System.out.println("[Журнал] Записано: " + defectType);
    }
    public List<String> getRecords() { return records; }
}

class RepairCrew implements DefectListener {
    private int callCount = 0;
    public void onDefectDetected(String section, String defectType) {
        callCount++;
        System.out.println("[Ремонтная бригада] Выезд на участок " + section);
    }
    public int getCallCount() { return callCount; }
}

class Dispatcher implements DefectListener {
    private int notifyCount = 0;
    public void onDefectDetected(String section, String defectType) {
        notifyCount++;
        System.out.println("[Диспетчер] Уведомление: " + section + " - " + defectType);
    }
    public int getNotifyCount() { return notifyCount; }
}

class ASUSystem implements DefectListener {
    private int updateCount = 0;
    public void onDefectDetected(String section, String defectType) {
        updateCount++;
        System.out.println("[АСУ] Данные обновлены: " + defectType);
    }
    public int getUpdateCount() { return updateCount; }
}
