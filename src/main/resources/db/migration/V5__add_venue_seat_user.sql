ALTER TABLE venues_seats ADD COLUMN user_id UUID REFERENCES users (id);
