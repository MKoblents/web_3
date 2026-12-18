ALTER TABLE area_versions ADD CONSTRAINT area_transform_is_finite CHECK (
    dx > '-Infinity'::double precision AND dx < 'Infinity'::double precision
    AND dy > '-Infinity'::double precision AND dy < 'Infinity'::double precision
    AND angle > '-Infinity'::double precision AND angle < 'Infinity'::double precision
) NOT VALID;

CREATE FUNCTION protect_published_area() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF OLD.status = 'PUBLISHED' THEN
        RAISE EXCEPTION 'Published areas are immutable' USING ERRCODE = '23514';
    END IF;
    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER protect_published_area
    BEFORE UPDATE OR DELETE ON area_versions
    FOR EACH ROW EXECUTE FUNCTION protect_published_area();

CREATE FUNCTION require_published_check_area() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM area_versions WHERE id = NEW.area_version_id AND status = 'PUBLISHED') THEN
        RAISE EXCEPTION 'Check results must reference a published area' USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER require_published_check_area
    BEFORE INSERT OR UPDATE OF area_version_id ON check_results
    FOR EACH ROW EXECUTE FUNCTION require_published_check_area();
