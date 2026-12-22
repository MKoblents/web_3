ALTER TABLE check_results
    DROP CONSTRAINT check_results_y_check,
    ADD CONSTRAINT check_results_y_check CHECK (y BETWEEN -5 AND 3);

ALTER TABLE comparison_changed_points
    DROP CONSTRAINT comparison_changed_points_y_check,
    ADD CONSTRAINT comparison_changed_points_y_check CHECK (y BETWEEN -5 AND 3);
