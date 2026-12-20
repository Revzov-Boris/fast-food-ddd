package ff.purchasing.domain;

import static ff.shared.Rules.*;

public class Delivery {
    public String id, status = "EXPECTED";
    public Boolean passed;

    public void move(String from, String to) {
        require(status.equals(from), "Недопустимый переход из " + status);
        status = to;
    }

    public void check(boolean passed) {
        move("ARRIVED", "CHECKED");
        this.passed = passed;
    }

    public void accept() {
        require(Boolean.TRUE.equals(passed), "Проверка не пройдена");
        move("CHECKED", "ACCEPTED");
    }

    public void reject() {
        require(Boolean.FALSE.equals(passed), "Нужна отрицательная проверка");
        move("CHECKED", "REJECTED");
    }
}
