DROP TRIGGER remove_old_tokens ON user_auth_tokens;
DROP FUNCTION remove_old_tokens();

DROP TRIGGER update_last_mod_timestamp ON news;
DROP TRIGGER update_last_mod_timestamp ON comments;
DROP FUNCTION update_last_mod_timestamp();
