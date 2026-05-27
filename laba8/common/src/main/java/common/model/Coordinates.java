package common.model;

import java.util.Objects;

/**
 * Класс для представления координат на плоскости.
 * Используется в классе {@link StudyGroup} для хранения местоположения учебной группы.
 *
 * <p>Поля класса:</p>
 * <ul>
 *   <li>{@code x} — координата по оси X (не может быть null)</li>
 *   <li>{@code y} — координата по оси Y (максимальное значение: 860)</li>
 * </ul>
 *
 * @see StudyGroup
 * @see StudyGroup#getCoordinates()
 */
public class Coordinates {
    /**
     * Координата по оси X.
     * Поле не может быть null.
     * Значение может быть любым (положительным, отрицательным, нулём).
     */
    private Long x;

    /**
     * Координата по оси Y.
     * Максимальное значение поля: 860.
     * Значение может быть отрицательным или нулём.
     */
    private double y;

    /**
     * Конструктор класса Coordinates.
     *
     * @param x координата по оси X (не может быть null)
     * @param y координата по оси Y (должна быть <= 860)
     * @throws IllegalArgumentException если x равен null или y > 860
     */
    public Coordinates(Long x, double y) {
        if (x == null) {
            throw new IllegalArgumentException("Координата x не может быть null");
        }
        if (y > 860) {
            throw new IllegalArgumentException("Координата y не может быть больше 860");
        }
        this.x = x;
        this.y = y;
    }

    /**
     * Возвращает координату по оси X.
     *
     * @return значение координаты x
     */
    public Long getX() {
        return x;
    }

    /**
     * Устанавливает координату по оси X.
     *
     * @param x новое значение координаты x (не может быть null)
     * @throws IllegalArgumentException если x равен null
     */
    public void setX(Long x) {
        if (x == null) {
            throw new IllegalArgumentException("Координата x не может быть null");
        }
        this.x = x;
    }

    /**
     * Возвращает координату по оси Y.
     *
     * @return значение координаты y
     */
    public double getY() {
        return y;
    }

    /**
     * Устанавливает координату по оси Y.
     *
     * @param y новое значение координаты y (должно быть <= 860)
     * @throws IllegalArgumentException если y > 860
     */
    public void setY(double y) {
        if (y > 860) {
            throw new IllegalArgumentException("Координата y не может быть больше 860");
        }
        this.y = y;
    }

    /**
     * Сравнивает текущий объект Coordinates с другим объектом на равенство.
     *
     * @param o объект для сравнения
     * @return true, если объекты равны; иначе false
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coordinates that = (Coordinates) o;
        return Double.compare(that.y, y) == 0 && Objects.equals(x, that.x);
    }

    /**
     * Возвращает хеш-код объекта на основе его полей.
     *
     * @return хеш-код объекта
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    /**
     * Возвращает строковое представление объекта Coordinates.
     *
     * @return строка в формате "Coordinates{x=..., y=...}"
     */
    @Override
    public String toString() {
        return "Coordinates{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
}
