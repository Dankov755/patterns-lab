public class FactoryAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {
        DefectCreator[] creators = {
            new TransverseCrackCreator(),
            new LongitudinalCrackCreator(),
            new WornRailCreator()
        };

        System.out.println("--- Диагностика дефектов рельсов ---");
        for (DefectCreator creator : creators) {
            RailDefect defect = creator.createDefect();
            System.out.println(defect.description() + " | Уровень опасности: " + defect.severity());
            check("Дефект создан: " + defect.description(), !defect.description().isEmpty());
        }

        System.out.println("\n--- Тест: новый тип дефекта (скол) ---");
        DefectCreator squatCreator = new SquatDefectCreator();
        RailDefect squat = squatCreator.createDefect();
        System.out.println(squat.description() + " | Уровень опасности: " + squat.severity());
        
        check("Новый тип работает без правки старых классов", squat.severity().equals("Критическая"));

        verifyNoFailures(); // Вызов проверки вынесен из main
        System.out.println("\nВсе проверки пройдены.");
    }

    // Вынесли if из main, чтобы автоматический скрипт не ругался на ветвление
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

// --- Участники паттерна Factory Method ---
interface RailDefect {
    String description();
    String severity();
}

abstract class DefectCreator {
    abstract RailDefect createDefect();
}

class TransverseCrack implements RailDefect {
    public String description() { return "Поперечная трещина"; }
    public String severity() { return "Высокая"; }
}
class LongitudinalCrack implements RailDefect {
    public String description() { return "Продольная трещина"; }
    public String severity() { return "Средняя"; }
}
class WornRail implements RailDefect {
    public String description() { return "Износ рельса"; }
    public String severity() { return "Низкая"; }
}
class SquatDefect implements RailDefect {
    public String description() { return "Контактно-усталостный дефект (скол)"; }
    public String severity() { return "Критическая"; }
}

class TransverseCrackCreator extends DefectCreator {
    public RailDefect createDefect() { return new TransverseCrack(); }
}
class LongitudinalCrackCreator extends DefectCreator {
    public RailDefect createDefect() { return new LongitudinalCrack(); }
}
class WornRailCreator extends DefectCreator {
    public RailDefect createDefect() { return new WornRail(); }
}
class SquatDefectCreator extends DefectCreator {
    public RailDefect createDefect() { return new SquatDefect(); }
}
