CREATE INDEX idx_results_user_area_radius
    ON check_results (user_id, area_version_id, r);
