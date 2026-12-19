SET NAMES utf8mb4;
UPDATE inventory_location
SET volume = ROUND(length * width * height / 1000000, 3),
    available_volume = ROUND(length * width * height / 1000000, 3);