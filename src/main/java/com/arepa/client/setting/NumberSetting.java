package com.arepa.client.setting;

/** Opción numérica con límites y pasos explícitos. */
public final class NumberSetting extends Setting<Double> {
    private final double minimum;
    private final double maximum;
    private final double step;

    public NumberSetting(String id, String name, String description, double defaultValue,
                         double minimum, double maximum, double step) {
        super(id, name, description, defaultValue);
        if (!Double.isFinite(minimum) || !Double.isFinite(maximum)
                || !Double.isFinite(step) || minimum > maximum || step <= 0) {
            throw new IllegalArgumentException("Rango o paso numérico inválido");
        }
        this.minimum = minimum;
        this.maximum = maximum;
        this.step = step;
        validate(defaultValue);
    }

    public double getMinimum() { return minimum; }
    public double getMaximum() { return maximum; }
    public double getStep() { return step; }

    @Override
    protected Double validate(Double value) {
        if (value == null || !Double.isFinite(value)
                || value < minimum || value > maximum) {
            throw new IllegalArgumentException("El valor debe ser finito y estar dentro del rango");
        }
        double steps = (value - minimum) / step;
        if (Math.abs(steps - Math.rint(steps)) > 1.0e-8) {
            throw new IllegalArgumentException("El valor no coincide con el paso configurado");
        }
        return value;
    }
}
