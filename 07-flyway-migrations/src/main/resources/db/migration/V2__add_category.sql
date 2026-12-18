ALTER TABLE product ADD COLUMN category VARCHAR(50) NOT NULL DEFAULT 'general';
CREATE INDEX idx_product_category ON product(category);
