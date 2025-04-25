CREATE FUNCTION remove_old_tokens() RETURNS TRIGGER AS $$
BEGIN
    DELETE FROM user_auth_tokens
    WHERE user_id::TEXT = NEW.user_id::TEXT AND expiry_date < now();
    RETURN NEW;
END
$$ LANGUAGE 'plpgsql';
