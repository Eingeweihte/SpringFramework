CREATE TRIGGER remove_old_tokens
    AFTER INSERT ON user_auth_tokens
    FOR EACH ROW
EXECUTE PROCEDURE remove_old_tokens();
