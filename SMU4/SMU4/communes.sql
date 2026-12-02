-- Drop table if exists
DROP TABLE IF EXISTS communes;

-- Create table communes
CREATE TABLE communes (
    province_id VARCHAR(255), commune_id VARCHAR(255), commune_name VARCHAR(255)
);

-- Insert data into communes
INSERT INTO communes (province_id, commune_id, commune_name) VALUES 
('b1fa8a80-a7cb-4d61-be70-f1543ee918de', '7d026e21-0c7c-42d5-8ae6-dbff8fd05f9c', 'Butaganzwa'),
('b1fa8a80-a7cb-4d61-be70-f1543ee918de', '10ccbba4-3b64-4177-ae27-addae4623fcb', 'Butihinda'),
('b1fa8a80-a7cb-4d61-be70-f1543ee918de', '8ba63171-6407-4da3-88db-38b232072ef5', 'Cankuzo'),
('b1fa8a80-a7cb-4d61-be70-f1543ee918de', 'c0104c9c-192f-4f0a-b80a-42cdcada28e9', 'Gisagara'),
('b1fa8a80-a7cb-4d61-be70-f1543ee918de', '84fc73b0-aa99-4f33-903f-a781c1bb2f06', 'Gisuru'),
('b1fa8a80-a7cb-4d61-be70-f1543ee918de', '593c48ab-3f53-4218-9de7-bc3b1e10e8c5', 'Muyinga'),
('b1fa8a80-a7cb-4d61-be70-f1543ee918de', '1b25d0b6-8b05-4454-a143-769a2a8547a3', 'Ruyigi'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '5a7ec1bf-68a6-4502-af17-1952cd834b6b', 'Bubanza'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '12dcf422-74e9-48e6-873c-0d8f421c2ff0', 'Bukinanyana'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', 'ad8d4e30-b917-41d5-912a-432ecf93f391', 'Cibitoke'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', 'ed0fe8d8-5f5f-4e84-bf94-6dc87cff01eb', 'Isare'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', 'c6ccd9ed-6ea1-4a64-9b1e-60b4f60aed35', 'Mpanda'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '0acd3684-24c0-48bc-9b5d-87790c452184', 'Mugere'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '237f3670-e6a5-4283-8ae2-c7b7e80ebb38', 'Mugina'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '0cf69dd2-d215-4b3d-9ded-ecde7c090665', 'Muhuta'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '597fb414-f0f2-461d-aff7-b0e11570d3be', 'Mukaza'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '608b38c5-ac77-4f2f-a560-ba1c28012dfc', 'Ntahangwa'),
('1c1e22b8-5523-45c0-b8a3-b1f405833e6a', '6a7a770e-616f-496b-91ea-49b443b44a3d', 'Rwibaga'),
('fdaa88b9-47b5-49f6-82fc-3173e2c4f3b5', 'dbbc5f9e-65b6-4b39-806d-14b54847726c', 'Bururi'),
('fdaa88b9-47b5-49f6-82fc-3173e2c4f3b5', '0f7fa13b-1977-4e74-bde5-db82e830e652', 'Makamba'),
('fdaa88b9-47b5-49f6-82fc-3173e2c4f3b5', '994eee93-dec9-45f6-a2e1-ada73a454f05', 'Matana'),
('fdaa88b9-47b5-49f6-82fc-3173e2c4f3b5', '595972d9-5ba3-4158-8788-558c48b0c1d1', 'Musongati'),
('fdaa88b9-47b5-49f6-82fc-3173e2c4f3b5', '200dee58-5ad4-4fed-87fc-cc7b778ac2cc', 'Nyanza'),
('fdaa88b9-47b5-49f6-82fc-3173e2c4f3b5', '713ca262-ead7-43be-9ec8-31da3df47c9c', 'Rumonge'),
('fdaa88b9-47b5-49f6-82fc-3173e2c4f3b5', '4c9e96b8-8a44-44f6-b32c-9bc1bb7e7672', 'Rutana'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', '3d7bbce6-e8eb-40b6-af09-3ac50fdc23d4', 'Busoni'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', '9a059519-9ece-4aa3-a68c-2492154d22fc', 'Kayanza'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', '47c5eaaa-5bb7-4e61-9011-7f22cd60931e', 'Kiremba'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', '5cb0dbc4-1fa6-44be-9b26-05ab3dcd4b6c', 'Kirundo'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', 'e956a332-4846-4ea0-9ae9-a8d45877e82a', 'Matongo'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', '106ba703-893b-4b76-8f84-274e140a3f97', 'Muhanga'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', '98645d69-676d-43b5-b524-2b45bebbe2ad', 'Ngozi'),
('4ffe5bc3-ec5e-442b-94c5-10c656651577', '43ba49f6-797d-4ae2-b3c6-8875b38e631d', 'Tangara'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', 'a380d66d-8658-41ee-9de9-a8ec32033793', 'Bugendana'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', 'f3c49c92-b0a0-4be6-aad3-9fe15663232c', 'Gishubi'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', 'ced05bbf-acba-4d83-8b26-3f4e1d225970', 'Gitega'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', 'd4937a24-250c-4aea-be5c-8a97a62a8bfb', 'Karusi'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', 'a57b76f8-5d3b-49f8-84d2-f8e8e0c90d8b', 'Kiganda'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', '9c14f745-9360-400b-9c43-b1b5b815883c', 'Muramvya'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', 'd5ae621c-0df7-4616-84a7-4649524ffe18', 'Mwaro'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', '904d936e-8088-4e87-971b-cb4e9850068b', 'Nyabihanga'),
('63df0628-8475-4b09-8003-d2f2b76e6c83', '0f8e8de4-1eab-44f6-81b6-d2d5ff040dc2', 'Shombo')
ON CONFLICT DO NOTHING;
