CREATE FUNCTION update_last_mod_timestamp() RETURNS TRIGGER AS $$
BEGIN
    NEW.last_modification_date = now();
    RETURN NEW;
END
$$ LANGUAGE 'plpgsql';
