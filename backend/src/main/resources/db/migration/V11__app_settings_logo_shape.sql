ALTER TABLE app_settings
    ADD COLUMN brand_logo_shape VARCHAR(20);

UPDATE app_settings
   SET brand_logo_shape = 'square'
 WHERE brand_logo_shape IS NULL;
