CREATE TRIGGER update_last_mod_timestamp
    BEFORE UPDATE ON news
    FOR EACH ROW
    WHEN (OLD.* IS DISTINCT FROM NEW.*)
EXECUTE PROCEDURE update_last_mod_timestamp();

CREATE TRIGGER update_last_mod_timestamp
    BEFORE UPDATE ON comments
    FOR EACH ROW
    WHEN (OLD.* IS DISTINCT FROM NEW.*)
EXECUTE PROCEDURE update_last_mod_timestamp();
