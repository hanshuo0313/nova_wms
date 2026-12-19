SET NAMES utf8mb4;
UPDATE wms_receipt_order SET receive_status=NULL, qc_status=NULL WHERE receipt_type <> 1;