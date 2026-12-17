SET NAMES utf8mb4;
DELETE g1 FROM wms_glossary g1 JOIN wms_glossary g2 ON g1.source_text=g2.source_text AND g1.target_lang=g2.target_lang AND g1.id>g2.id;
UPDATE wms_glossary SET target_text='Outbound' WHERE source_text='出库' AND target_lang='en';
UPDATE wms_glossary SET target_text='Inbound' WHERE source_text='入库' AND target_lang='en';