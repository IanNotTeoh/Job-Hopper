INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '1 Riccarton Road', 'Riccarton', 'Christchurch', '8041', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='1 Riccarton Road' AND suburb='Riccarton' AND city='Christchurch' AND postcode='8041' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '2 Clarence Street', 'Riccarton', 'Christchurch', '8041', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='2 Clarence Street' AND suburb='Riccarton' AND city='Christchurch' AND postcode='8041' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '3 Hansons Lane', 'Upper Riccarton', 'Christchurch', '8041', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='3 Hansons Lane' AND suburb='Upper Riccarton' AND city='Christchurch' AND postcode='8041' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '4 Wainui Street', 'Riccarton', 'Christchurch', '8041', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='4 Wainui Street' AND suburb='Riccarton' AND city='Christchurch' AND postcode='8041' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '5 Mandeville Street', 'Riccarton', 'Christchurch', '8011', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='5 Mandeville Street' AND suburb='Riccarton' AND city='Christchurch' AND postcode='8011' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '6 Lincoln Road', 'Addington', 'Christchurch', '8024', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='6 Lincoln Road' AND suburb='Addington' AND city='Christchurch' AND postcode='8024' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '7 Barrington Street', 'Spreydon', 'Christchurch', '8024', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='7 Barrington Street' AND suburb='Spreydon' AND city='Christchurch' AND postcode='8024' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '8 Colombo Street', 'Sydenham', 'Christchurch', '8023', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='8 Colombo Street' AND suburb='Sydenham' AND city='Christchurch' AND postcode='8023' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '9 Ensors Road', 'Opawa', 'Christchurch', '8023', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='9 Ensors Road' AND suburb='Opawa' AND city='Christchurch' AND postcode='8023' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '10 Ferry Road', 'Woolston', 'Christchurch', '8023', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='10 Ferry Road' AND suburb='Woolston' AND city='Christchurch' AND postcode='8023' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '11 Bealey Avenue', 'St Albans', 'Christchurch', '8014', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='11 Bealey Avenue' AND suburb='St Albans' AND city='Christchurch' AND postcode='8014' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '12 Rutland Street', 'St Albans', 'Christchurch', '8052', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='12 Rutland Street' AND suburb='St Albans' AND city='Christchurch' AND postcode='8052' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '13 Papanui Road', 'Merivale', 'Christchurch', '8014', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='13 Papanui Road' AND suburb='Merivale' AND city='Christchurch' AND postcode='8014' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '14 Idris Road', 'Fendalton', 'Christchurch', '8052', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='14 Idris Road' AND suburb='Fendalton' AND city='Christchurch' AND postcode='8052' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '15 Clyde Road', 'Ilam', 'Christchurch', '8041', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='15 Clyde Road' AND suburb='Ilam' AND city='Christchurch' AND postcode='8041' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '16 Maidstone Road', 'Ilam', 'Christchurch', '8041', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='16 Maidstone Road' AND suburb='Ilam' AND city='Christchurch' AND postcode='8041' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '17 Memorial Avenue', 'Burnside', 'Christchurch', '8053', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='17 Memorial Avenue' AND suburb='Burnside' AND city='Christchurch' AND postcode='8053' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '18 Wairakei Road', 'Bryndwr', 'Christchurch', '8052', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='18 Wairakei Road' AND suburb='Bryndwr' AND city='Christchurch' AND postcode='8052' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '19 Innes Road', 'Mairehau', 'Christchurch', '8052', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='19 Innes Road' AND suburb='Mairehau' AND city='Christchurch' AND postcode='8052' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '20 Marshland Road', 'Shirley', 'Christchurch', '8061', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='20 Marshland Road' AND suburb='Shirley' AND city='Christchurch' AND postcode='8061' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '21 East Street', 'Allenton', 'Ashburton', '7700', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='21 East Street' AND suburb='Allenton' AND city='Ashburton' AND postcode='7700' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '22 Kermode Street', 'Hampstead', 'Ashburton', '7700', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='22 Kermode Street' AND suburb='Hampstead' AND city='Ashburton' AND postcode='7700' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '23 Tancred Street', 'Ashburton Central', 'Ashburton', '7700', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='23 Tancred Street' AND suburb='Ashburton Central' AND city='Ashburton' AND postcode='7700' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '24 Elizabeth Street', 'Netherby', 'Ashburton', '7700', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='24 Elizabeth Street' AND suburb='Netherby' AND city='Ashburton' AND postcode='7700' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '25 Walnut Avenue', 'Ashburton Central', 'Ashburton', '7700', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='25 Walnut Avenue' AND suburb='Ashburton Central' AND city='Ashburton' AND postcode='7700' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '26 East Belt', 'Ashburton Central', 'Ashburton', '7700', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='26 East Belt' AND suburb='Ashburton Central' AND city='Ashburton' AND postcode='7700' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '27 King Street', 'Temuka', 'Temuka', '7920', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='27 King Street' AND suburb='Temuka' AND city='Temuka' AND postcode='7920' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '28 Murray Street', 'Temuka', 'Temuka', '7920', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='28 Murray Street' AND suburb='Temuka' AND city='Temuka' AND postcode='7920' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '29 Talbot Street', 'Geraldine', 'Geraldine', '7930', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='29 Talbot Street' AND suburb='Geraldine' AND city='Geraldine' AND postcode='7930' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '30 Wilson Street', 'Geraldine', 'Geraldine', '7930', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='30 Wilson Street' AND suburb='Geraldine' AND city='Geraldine' AND postcode='7930' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '31 Queen Street', 'Waimate', 'Waimate', '7924', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='31 Queen Street' AND suburb='Waimate' AND city='Waimate' AND postcode='7924' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '32 Shearman Street', 'Waimate', 'Waimate', '7924', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='32 Shearman Street' AND suburb='Waimate' AND city='Waimate' AND postcode='7924' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '33 High Street', 'Timaru Central', 'Timaru', '7910', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='33 High Street' AND suburb='Timaru Central' AND city='Timaru' AND postcode='7910' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '34 Stafford Street', 'Timaru Central', 'Timaru', '7910', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='34 Stafford Street' AND suburb='Timaru Central' AND city='Timaru' AND postcode='7910' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '35 Theodosia Street', 'Timaru Central', 'Timaru', '7910', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='35 Theodosia Street' AND suburb='Timaru Central' AND city='Timaru' AND postcode='7910' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '36 Otipua Road', 'Timaru South', 'Timaru', '7910', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='36 Otipua Road' AND suburb='Timaru South' AND city='Timaru' AND postcode='7910' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '37 Wai-iti Road', 'Marchwiel', 'Timaru', '7910', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='37 Wai-iti Road' AND suburb='Marchwiel' AND city='Timaru' AND postcode='7910' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '38 Evans Street', 'Seaview', 'Timaru', '7910', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='38 Evans Street' AND suburb='Seaview' AND city='Timaru' AND postcode='7910' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '39 Church Street', 'Seaview', 'Timaru', '7910', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='39 Church Street' AND suburb='Seaview' AND city='Timaru' AND postcode='7910' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '40 King Street', 'Pleasant Point', 'Pleasant Point', '7903', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='40 King Street' AND suburb='Pleasant Point' AND city='Pleasant Point' AND postcode='7903' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '41 High Street', 'Rangiora', 'Rangiora', '7400', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='41 High Street' AND suburb='Rangiora' AND city='Rangiora' AND postcode='7400' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '42 Victoria Street', 'Rangiora', 'Rangiora', '7400', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='42 Victoria Street' AND suburb='Rangiora' AND city='Rangiora' AND postcode='7400' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '43 Alfred Street', 'Rangiora', 'Rangiora', '7400', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='43 Alfred Street' AND suburb='Rangiora' AND city='Rangiora' AND postcode='7400' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '44 King Street', 'Rangiora', 'Rangiora', '7400', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='44 King Street' AND suburb='Rangiora' AND city='Rangiora' AND postcode='7400' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '45 Percival Street', 'Rangiora', 'Rangiora', '7400', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='45 Percival Street' AND suburb='Rangiora' AND city='Rangiora' AND postcode='7400' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '46 High Street', 'Kaiapoi', 'Kaiapoi', '7630', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='46 High Street' AND suburb='Kaiapoi' AND city='Kaiapoi' AND postcode='7630' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '47 Williams Street', 'Kaiapoi', 'Kaiapoi', '7630', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='47 Williams Street' AND suburb='Kaiapoi' AND city='Kaiapoi' AND postcode='7630' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '48 Hilton Street', 'Kaiapoi', 'Kaiapoi', '7630', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='48 Hilton Street' AND suburb='Kaiapoi' AND city='Kaiapoi' AND postcode='7630' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '49 Beach Road', 'Kaiapoi', 'Kaiapoi', '7630', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='49 Beach Road' AND suburb='Kaiapoi' AND city='Kaiapoi' AND postcode='7630' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '50 Sewell Street', 'Kaiapoi', 'Kaiapoi', '7630', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='50 Sewell Street' AND suburb='Kaiapoi' AND city='Kaiapoi' AND postcode='7630' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '51 Tainui Street', 'Greymouth', 'Greymouth', '7805', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='51 Tainui Street' AND suburb='Greymouth' AND city='Greymouth' AND postcode='7805' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '52 Mackay Street', 'Greymouth', 'Greymouth', '7805', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='52 Mackay Street' AND suburb='Greymouth' AND city='Greymouth' AND postcode='7805' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '53 Herbert Street', 'Greymouth', 'Greymouth', '7805', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='53 Herbert Street' AND suburb='Greymouth' AND city='Greymouth' AND postcode='7805' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '54 Guinness Street', 'Greymouth', 'Greymouth', '7805', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='54 Guinness Street' AND suburb='Greymouth' AND city='Greymouth' AND postcode='7805' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '55 Boundary Street', 'Greymouth', 'Greymouth', '7805', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='55 Boundary Street' AND suburb='Greymouth' AND city='Greymouth' AND postcode='7805' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '56 Revell Street', 'Hokitika', 'Hokitika', '7810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='56 Revell Street' AND suburb='Hokitika' AND city='Hokitika' AND postcode='7810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '57 Weld Street', 'Hokitika', 'Hokitika', '7810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='57 Weld Street' AND suburb='Hokitika' AND city='Hokitika' AND postcode='7810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '58 Hamilton Street', 'Hokitika', 'Hokitika', '7810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='58 Hamilton Street' AND suburb='Hokitika' AND city='Hokitika' AND postcode='7810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '59 Tancred Street', 'Hokitika', 'Hokitika', '7810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='59 Tancred Street' AND suburb='Hokitika' AND city='Hokitika' AND postcode='7810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '60 Sewell Street', 'Hokitika', 'Hokitika', '7810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='60 Sewell Street' AND suburb='Hokitika' AND city='Hokitika' AND postcode='7810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '61 George Street', 'Central Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='61 George Street' AND suburb='Central Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '62 Princes Street', 'Central Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='62 Princes Street' AND suburb='Central Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '63 St Andrew Street', 'Central Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='63 St Andrew Street' AND suburb='Central Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '64 Cumberland Street', 'Central Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='64 Cumberland Street' AND suburb='Central Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '65 Castle Street', 'North Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='65 Castle Street' AND suburb='North Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '66 Albany Street', 'North Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='66 Albany Street' AND suburb='North Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '67 Great King Street', 'North Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='67 Great King Street' AND suburb='North Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '68 Filleul Street', 'Central Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='68 Filleul Street' AND suburb='Central Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '69 Hanover Street', 'Central Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='69 Hanover Street' AND suburb='Central Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '70 Stafford Street', 'Central Dunedin', 'Dunedin', '9016', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='70 Stafford Street' AND suburb='Central Dunedin' AND city='Dunedin' AND postcode='9016' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '71 Tay Street', 'Invercargill Central', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='71 Tay Street' AND suburb='Invercargill Central' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '72 Dee Street', 'Invercargill Central', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='72 Dee Street' AND suburb='Invercargill Central' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '73 Kelvin Street', 'Invercargill Central', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='73 Kelvin Street' AND suburb='Invercargill Central' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '74 Gala Street', 'Invercargill Central', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='74 Gala Street' AND suburb='Invercargill Central' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '75 Don Street', 'Invercargill Central', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='75 Don Street' AND suburb='Invercargill Central' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '76 Elles Road', 'Strathern', 'Invercargill', '9812', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='76 Elles Road' AND suburb='Strathern' AND city='Invercargill' AND postcode='9812' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '77 Otepuni Avenue', 'Strathern', 'Invercargill', '9812', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='77 Otepuni Avenue' AND suburb='Strathern' AND city='Invercargill' AND postcode='9812' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '78 Victoria Avenue', 'Avenal', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='78 Victoria Avenue' AND suburb='Avenal' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '79 Yarrow Street', 'Gladstone', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='79 Yarrow Street' AND suburb='Gladstone' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '80 Racecourse Road', 'Glengarry', 'Invercargill', '9810', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='80 Racecourse Road' AND suburb='Glengarry' AND city='Invercargill' AND postcode='9810' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '81 Maxwell Road', 'Blenheim Central', 'Blenheim', '7201', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='81 Maxwell Road' AND suburb='Blenheim Central' AND city='Blenheim' AND postcode='7201' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '82 Seymour Street', 'Blenheim Central', 'Blenheim', '7201', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='82 Seymour Street' AND suburb='Blenheim Central' AND city='Blenheim' AND postcode='7201' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '83 Scott Street', 'Blenheim Central', 'Blenheim', '7201', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='83 Scott Street' AND suburb='Blenheim Central' AND city='Blenheim' AND postcode='7201' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '84 Alfred Street', 'Blenheim Central', 'Blenheim', '7201', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='84 Alfred Street' AND suburb='Blenheim Central' AND city='Blenheim' AND postcode='7201' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '85 Nelson Street', 'Blenheim Central', 'Blenheim', '7201', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='85 Nelson Street' AND suburb='Blenheim Central' AND city='Blenheim' AND postcode='7201' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '86 Trafalgar Street', 'Nelson Central', 'Nelson', '7010', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='86 Trafalgar Street' AND suburb='Nelson Central' AND city='Nelson' AND postcode='7010' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '87 Hardy Street', 'Nelson Central', 'Nelson', '7010', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='87 Hardy Street' AND suburb='Nelson Central' AND city='Nelson' AND postcode='7010' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '88 Bridge Street', 'Nelson Central', 'Nelson', '7010', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='88 Bridge Street' AND suburb='Nelson Central' AND city='Nelson' AND postcode='7010' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '89 Collingwood Street', 'Nelson Central', 'Nelson', '7010', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='89 Collingwood Street' AND suburb='Nelson Central' AND city='Nelson' AND postcode='7010' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '90 Halifax Street', 'Nelson Central', 'Nelson', '7010', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='90 Halifax Street' AND suburb='Nelson Central' AND city='Nelson' AND postcode='7010' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '91 Shotover Street', 'Queenstown', 'Queenstown', '9300', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='91 Shotover Street' AND suburb='Queenstown' AND city='Queenstown' AND postcode='9300' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '92 Beach Street', 'Queenstown', 'Queenstown', '9300', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='92 Beach Street' AND suburb='Queenstown' AND city='Queenstown' AND postcode='9300' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '93 Rees Street', 'Queenstown', 'Queenstown', '9300', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='93 Rees Street' AND suburb='Queenstown' AND city='Queenstown' AND postcode='9300' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '94 Stanley Street', 'Queenstown', 'Queenstown', '9300', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='94 Stanley Street' AND suburb='Queenstown' AND city='Queenstown' AND postcode='9300' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '95 Gorge Road', 'Queenstown', 'Queenstown', '9300', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='95 Gorge Road' AND suburb='Queenstown' AND city='Queenstown' AND postcode='9300' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '96 Ardmore Street', 'Wanaka', 'Wanaka', '9305', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='96 Ardmore Street' AND suburb='Wanaka' AND city='Wanaka' AND postcode='9305' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '97 Helwick Street', 'Wanaka', 'Wanaka', '9305', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='97 Helwick Street' AND suburb='Wanaka' AND city='Wanaka' AND postcode='9305' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '98 Brownston Street', 'Wanaka', 'Wanaka', '9305', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='98 Brownston Street' AND suburb='Wanaka' AND city='Wanaka' AND postcode='9305' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '99 Plantation Road', 'Wanaka', 'Wanaka', '9305', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='99 Plantation Road' AND suburb='Wanaka' AND city='Wanaka' AND postcode='9305' AND country='New Zealand'
);

INSERT INTO locations (street_address, suburb, city, postcode, country)
SELECT '100 Lakeside Road', 'Wanaka', 'Wanaka', '9305', 'New Zealand'
    WHERE NOT EXISTS (
    SELECT 1 FROM locations WHERE street_address='100 Lakeside Road' AND suburb='Wanaka' AND city='Wanaka' AND postcode='9305' AND country='New Zealand'
);


INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #1',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-06-30 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #1');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #2',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-06-29 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #2');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #3',
       'Install new flooring and repaint the living room',
       '2025-06-28 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #3');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #4',
       'Finish the basement with insulation and new lighting',
       '2025-06-27 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #4');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #5',
       'Turn attic space into a guest bedroom with skylights',
       '2025-06-26 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #5');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #6',
       'Create a multi-functional garage space with storage',
       '2025-06-25 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #6');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #7', 'Expand master bedroom with a walk-in closet', '2025-06-24 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #7');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #8', 'Rebuild the outdoor deck with composite materials', '2025-06-23 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #8');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #9', 'Design a productive and aesthetic home office', '2025-06-22 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #9');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #10',
       'Upgrade laundry area with better plumbing and counters',
       '2025-06-21 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #10');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #11',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-06-20 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #11');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #12',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-06-19 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #12');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #13',
       'Install new flooring and repaint the living room',
       '2025-06-18 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #13');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #14',
       'Finish the basement with insulation and new lighting',
       '2025-06-17 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #14');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #15',
       'Turn attic space into a guest bedroom with skylights',
       '2025-06-16 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #15');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #16',
       'Create a multi-functional garage space with storage',
       '2025-06-15 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #16');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #17', 'Expand master bedroom with a walk-in closet', '2025-06-14 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #17');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #18', 'Rebuild the outdoor deck with composite materials', '2025-06-13 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #18');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #19', 'Design a productive and aesthetic home office', '2025-06-12 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #19');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #20',
       'Upgrade laundry area with better plumbing and counters',
       '2025-06-11 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #20');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #21',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-06-10 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #21');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #22',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-06-09 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #22');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #23',
       'Install new flooring and repaint the living room',
       '2025-06-08 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #23');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #24',
       'Finish the basement with insulation and new lighting',
       '2025-06-07 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #24');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #25',
       'Turn attic space into a guest bedroom with skylights',
       '2025-06-06 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #25');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #26',
       'Create a multi-functional garage space with storage',
       '2025-06-05 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #26');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #27', 'Expand master bedroom with a walk-in closet', '2025-06-04 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #27');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #28', 'Rebuild the outdoor deck with composite materials', '2025-06-03 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #28');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #29', 'Design a productive and aesthetic home office', '2025-06-02 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #29');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #30',
       'Upgrade laundry area with better plumbing and counters',
       '2025-06-01 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #30');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #31',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-31 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #31');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #32',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-05-30 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #32');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #33',
       'Install new flooring and repaint the living room',
       '2025-05-29 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #33');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #34',
       'Finish the basement with insulation and new lighting',
       '2025-05-28 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #34');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #35',
       'Turn attic space into a guest bedroom with skylights',
       '2025-05-27 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #35');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #36',
       'Create a multi-functional garage space with storage',
       '2025-05-26 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #36');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #37', 'Expand master bedroom with a walk-in closet', '2025-05-25 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #37');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #38', 'Rebuild the outdoor deck with composite materials', '2025-05-24 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #38');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #39', 'Design a productive and aesthetic home office', '2025-05-23 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #39');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #40',
       'Upgrade laundry area with better plumbing and counters',
       '2025-05-22 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #40');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #41',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-21 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #41');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #42',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-05-20 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #42');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #43',
       'Install new flooring and repaint the living room',
       '2025-05-19 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #43');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #44',
       'Finish the basement with insulation and new lighting',
       '2025-05-18 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #44');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #45',
       'Turn attic space into a guest bedroom with skylights',
       '2025-05-17 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #45');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #46',
       'Create a multi-functional garage space with storage',
       '2025-05-16 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #46');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #47', 'Expand master bedroom with a walk-in closet', '2025-05-15 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #47');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #48', 'Rebuild the outdoor deck with composite materials', '2025-05-14 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #48');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #49', 'Design a productive and aesthetic home office', '2025-05-13 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #49');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #50',
       'Upgrade laundry area with better plumbing and counters',
       '2025-05-12 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #50');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #51',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-11 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #51');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #52',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-05-10 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #52');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #53',
       'Install new flooring and repaint the living room',
       '2025-05-09 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #53');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #54',
       'Finish the basement with insulation and new lighting',
       '2025-05-08 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #54');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #55',
       'Turn attic space into a guest bedroom with skylights',
       '2025-05-07 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #55');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #56',
       'Create a multi-functional garage space with storage',
       '2025-05-06 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #56');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #57', 'Expand master bedroom with a walk-in closet', '2025-05-05 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #57');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #58', 'Rebuild the outdoor deck with composite materials', '2025-05-04 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #58');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #59', 'Design a productive and aesthetic home office', '2025-05-03 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #59');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #60',
       'Upgrade laundry area with better plumbing and counters',
       '2025-05-02 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #60');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #61',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-01 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #61');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #62',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-04-30 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #62');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #63',
       'Install new flooring and repaint the living room',
       '2025-04-29 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #63');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #64',
       'Finish the basement with insulation and new lighting',
       '2025-04-28 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #64');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #65',
       'Turn attic space into a guest bedroom with skylights',
       '2025-04-27 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #65');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #66',
       'Create a multi-functional garage space with storage',
       '2025-04-26 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #66');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #67', 'Expand master bedroom with a walk-in closet', '2025-04-25 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #67');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #68', 'Rebuild the outdoor deck with composite materials', '2025-04-24 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #68');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #69', 'Design a productive and aesthetic home office', '2025-04-23 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #69');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #70',
       'Upgrade laundry area with better plumbing and counters',
       '2025-04-22 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #70');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #71',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-04-21 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #71');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #72',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-04-20 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #72');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #73',
       'Install new flooring and repaint the living room',
       '2025-04-19 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #73');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #74',
       'Finish the basement with insulation and new lighting',
       '2025-04-18 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #74');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #75',
       'Turn attic space into a guest bedroom with skylights',
       '2025-04-17 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #75');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #76',
       'Create a multi-functional garage space with storage',
       '2025-04-16 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #76');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #77', 'Expand master bedroom with a walk-in closet', '2025-04-15 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #77');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #78', 'Rebuild the outdoor deck with composite materials', '2025-04-14 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #78');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #79', 'Design a productive and aesthetic home office', '2025-04-13 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #79');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #80',
       'Upgrade laundry area with better plumbing and counters',
       '2025-04-12 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #80');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #81',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-04-11 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #81');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #82',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-04-10 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #82');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #83',
       'Install new flooring and repaint the living room',
       '2025-04-09 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #83');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #84',
       'Finish the basement with insulation and new lighting',
       '2025-04-08 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #84');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #85',
       'Turn attic space into a guest bedroom with skylights',
       '2025-04-07 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #85');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #86',
       'Create a multi-functional garage space with storage',
       '2025-04-06 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #86');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #87', 'Expand master bedroom with a walk-in closet', '2025-04-05 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #87');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #88', 'Rebuild the outdoor deck with composite materials', '2025-04-04 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #88');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #89', 'Design a productive and aesthetic home office', '2025-04-03 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #89');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #90',
       'Upgrade laundry area with better plumbing and counters',
       '2025-04-02 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #90');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #91',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-04-01 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Kitchen Renovation #91');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #92',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-03-31 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bathroom Upgrade #92');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #93',
       'Install new flooring and repaint the living room',
       '2025-03-30 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Living Room Makeover #93');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #94',
       'Finish the basement with insulation and new lighting',
       '2025-03-29 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Basement Finishing #94');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #95',
       'Turn attic space into a guest bedroom with skylights',
       '2025-03-28 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Attic Remodel #95');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #96',
       'Create a multi-functional garage space with storage',
       '2025-03-27 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Garage Transformation #96');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #97', 'Expand master bedroom with a walk-in closet', '2025-03-26 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Bedroom Expansion #97');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #98', 'Rebuild the outdoor deck with composite materials', '2025-03-25 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Deck Rebuild #98');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #99', 'Design a productive and aesthetic home office', '2025-03-24 03:10:24', 3, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Home Office Setup #99');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #100',
       'Upgrade laundry area with better plumbing and counters',
       '2025-03-23 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Laundry Room Renovation #100');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Full Renovation Record',
       'This renovation record has 10 pages of jobs, 5 rooms',
       '2025-03-23 03:10:24',
       3,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 3 AND name = 'Full Renovation Record');



INSERT INTO room (name, renovation_id)
SELECT 'Kitchen', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Kitchen'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Living Room', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Living Room'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Bathroom', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Bathroom'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Bedroom 1', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Bedroom 1'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Bedroom 2', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Bedroom 2'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Garage', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Garage'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Laundry Room', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Laundry Room'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Dining Room', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Dining Room'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Office', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Office'
                    AND renovation_id = 101);

INSERT INTO room (name, renovation_id)
SELECT 'Hallway', 101
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Hallway'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job with tags', 'Description for job 1', 'bi-screwdriver', '2050-06-20', 101, 1, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job with tags'
                    AND renovation_id = 101);

INSERT INTO tag (name)
SELECT 'Electrical'
    WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Electrical');

INSERT INTO job_tag (job_id, tag_id)
SELECT 1, tag_id
FROM tag
WHERE name = 'Electrical'
  AND NOT EXISTS (SELECT 1 FROM job_tag t WHERE t.job_id = 1 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Plumbing'
    WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Plumbing');

INSERT INTO job_tag (job_id, tag_id)
SELECT 1, tag_id
FROM tag
WHERE name = 'Plumbing'
  AND NOT EXISTS (SELECT 1 FROM job_tag t WHERE t.job_id = 1 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Painting'
    WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Painting');

INSERT INTO job_tag (job_id, tag_id)
SELECT 1, tag_id
FROM tag
WHERE name = 'Painting'
  AND NOT EXISTS (SELECT 1 FROM job_tag t WHERE t.job_id = 1 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Flooring'
    WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Flooring');

INSERT INTO job_tag (job_id, tag_id)
SELECT 1, tag_id
FROM tag
WHERE name = 'Flooring'
  AND NOT EXISTS (SELECT 1 FROM job_tag t WHERE t.job_id = 1 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Demolition'
    WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Demolition');

INSERT INTO job_tag (job_id, tag_id)
SELECT 1, tag_id
FROM tag
WHERE name = 'Demolition'
  AND NOT EXISTS (SELECT 1 FROM job_tag t WHERE t.job_id = 1 AND t.tag_id = tag.tag_id);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 2', 'Description for job 2', 'bi-screwdriver', '2036-07-01', 101, 2, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 2'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 101', 'Description for job 101', 'bi-screwdriver', '2036-07-02', 101, 3, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 4', 'Description for job 4', 'bi-screwdriver', '2036-07-20', 101, 4, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 4'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 5', 'Description for job 5', 'bi-screwdriver', '2036-07-04', 101, 5, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 5'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 6', 'Description for job 6', 'bi-screwdriver', '2026-07-05', 101, 6, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 6'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 7', 'Description for job 7', 'bi-screwdriver', '2026-07-06', 101, 7, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 7'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 8', 'Description for job 8', 'bi-screwdriver', '2035-07-07', 101, 8, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 8'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 9', 'Description for job 9', 'bi-screwdriver', '2035-07-08', 101, 9, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 9'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Nathans Fab Job', 'slay nathan help nathan slay', 'bi-screwdriver', '2032-11-21', 101, 10, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Nathans Fab Job'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 11', 'Description for job 11', 'bi-screwdriver', '2035-07-10', 101, 11, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 11'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 12', 'Description for job 12', 'bi-screwdriver', '2035-07-11', 101, 12, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 12'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1101', 'Description for job 1101', 'bi-screwdriver', '2035-07-12', 101, 13, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 14', 'Description for job 14', 'bi-screwdriver', '2035-07-20', 101, 14, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 14'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 15', 'Description for job 15', 'bi-screwdriver', '2035-07-14', 101, 15, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 15'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 16', 'Description for job 16', 'bi-screwdriver', '2035-07-15', 101, 16, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 16'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 17', 'Description for job 17', 'bi-screwdriver', '2035-07-16', 101, 17, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 17'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 18', 'Description for job 18', 'bi-screwdriver', '2035-07-17', 101, 18, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 18'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 19', 'Description for job 19', 'bi-screwdriver', '2035-07-18', 101, 19, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 19'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 20', 'Description for job 20', 'bi-screwdriver', '2035-07-19', 101, 20, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 20'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 21', 'Description for job 21', 'bi-screwdriver', '2035-07-20', 101, 21, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 21'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 22', 'Description for job 22', 'bi-screwdriver', '2035-07-21', 101, 22, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 22'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 2101', 'Description for job 2101', 'bi-screwdriver', '2035-07-22', 101, 23, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 2101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 24', 'Description for job 24', 'bi-screwdriver', '2035-07-20', 101, 24, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 24'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 25', 'Description for job 25', 'bi-screwdriver', '2035-07-24', 101, 25, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 25'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 26', 'Description for job 26', 'bi-screwdriver', '2045-07-25', 101, 26, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 26'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 27', 'Description for job 27', 'bi-screwdriver', '2035-07-26', 101, 27, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 27'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 28', 'Description for job 28', 'bi-screwdriver', '2035-07-27', 101, 28, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 28'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 29', 'Description for job 29', 'bi-screwdriver', '2055-07-28', 101, 29, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 29'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1010', 'Description for job 1010', 'bi-screwdriver', '2028-07-29', 101, 30, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1010'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1011', 'Description for job 1011', 'bi-screwdriver', '2027-06-20', 101, 31, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1011'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1012', 'Description for job 1012', 'bi-screwdriver', '2028-07-01', 101, 32, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1012'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 101101', 'Description for job 101101', 'bi-screwdriver', '2026-07-02', 101, 33, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 101101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1014', 'Description for job 1014', 'bi-screwdriver', '2027-07-20', 101, 34, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1014'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1015', 'Description for job 1015', 'bi-screwdriver', '2028-07-04', 101, 35, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1015'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1016', 'Description for job 1016', 'bi-screwdriver', '2028-07-05', 101, 36, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1016'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1017', 'Description for job 1017', 'bi-screwdriver', '2027-07-06', 101, 37, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1017'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1018', 'Description for job 1018', 'bi-screwdriver', '2028-07-07', 101, 38, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1018'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 1019', 'Description for job 1019', 'bi-screwdriver', '2026-07-08', 101, 39, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 1019'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 40', 'Description for job 40', 'bi-screwdriver', '2035-07-09', 101, 40, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 40'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 41', 'Description for job 41', 'bi-screwdriver', '2065-07-10', 101, 41, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 41'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 42', 'Description for job 42', 'bi-screwdriver', '2026-07-11', 101, 42, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 42'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 4101', 'Description for job 4101', 'bi-screwdriver', '2027-07-12', 101, 43, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 4101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 44', 'Description for job 44', 'bi-screwdriver', '2027-07-20', 101, 44, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 44'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 45', 'Description for job 45', 'bi-screwdriver', '2028-07-14', 101, 45, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 45'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 46', 'Description for job 46', 'bi-screwdriver', '2028-07-15', 101, 46, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 46'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 47', 'Description for job 47', 'bi-screwdriver', '2027-07-16', 101, 47, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 47'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 48', 'Description for job 48', 'bi-screwdriver', '2027-07-17', 101, 48, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 48'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 49', 'Description for job 49', 'bi-screwdriver', '2028-07-18', 101, 49, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 49'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 50', 'Description for job 50', 'bi-screwdriver', '2027-07-19', 101, 50, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 50'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 51', 'Description for job 51', 'bi-screwdriver', '2028-07-20', 101, 51, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 51'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 52', 'Description for job 52', 'bi-screwdriver', '2027-07-21', 101, 52, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 52'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 5101', 'Description for job 5101', 'bi-screwdriver', '2027-07-22', 101, 53, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 5101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 54', 'Description for job 54', 'bi-screwdriver', '2027-07-20', 101, 54, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 54'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 55', 'Description for job 55', 'bi-screwdriver', '2027-07-24', 101, 55, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 55'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 56', 'Description for job 56', 'bi-screwdriver', '2028-07-25', 101, 56, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 56'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 57', 'Description for job 57', 'bi-screwdriver', '2029-07-26', 101, 57, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 57'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 58', 'Description for job 58', 'bi-screwdriver', '2026-07-27', 101, 58, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 58'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 59', 'Description for job 59', 'bi-screwdriver', '2026-07-28', 101, 59, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 59'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 60', 'Description for job 60', 'bi-screwdriver', '2028-07-29', 101, 60, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 60'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 61', 'Description for job 61', 'bi-screwdriver', '2028-06-20', 101, 61, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 61'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 62', 'Description for job 62', 'bi-screwdriver', '2026-07-01', 101, 62, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 62'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 6101', 'Description for job 6101', 'bi-screwdriver', '2028-07-02', 101, 63, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 6101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 64', 'Description for job 64', 'bi-screwdriver', '2028-07-20', 101, 64, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 64'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 65', 'Description for job 65', 'bi-screwdriver', '2027-07-04', 101, 65, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 65'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 66', 'Description for job 66', 'bi-screwdriver', '2027-07-05', 101, 66, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 66'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 67', 'Description for job 67', 'bi-screwdriver', '2027-07-06', 101, 67, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 67'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 68', 'Description for job 68', 'bi-screwdriver', '2027-07-07', 101, 68, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 68'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 69', 'Description for job 69', 'bi-screwdriver', '2026-07-08', 101, 69, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 69'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 70', 'Description for job 70', 'bi-screwdriver', '2029-07-09', 101, 70, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 70'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 71', 'Description for job 71', 'bi-screwdriver', '2027-07-10', 101, 71, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 71'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 72', 'Description for job 72', 'bi-screwdriver', '2027-07-11', 101, 72, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 72'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 7101', 'Description for job 7101', 'bi-screwdriver', '2027-07-12', 101, 73, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 7101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 74', 'Description for job 74', 'bi-screwdriver', '2026-07-20', 101, 74, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 74'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 75', 'Description for job 75', 'bi-screwdriver', '2028-07-14', 101, 75, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 75'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 76', 'Description for job 76', 'bi-screwdriver', '2027-07-15', 101, 76, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 76'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 77', 'Description for job 77', 'bi-screwdriver', '2027-07-16', 101, 77, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 77'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 78', 'Description for job 78', 'bi-screwdriver', '2028-07-17', 101, 78, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 78'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 79', 'Description for job 79', 'bi-screwdriver', '2027-07-18', 101, 79, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 79'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 80', 'Description for job 80', 'bi-screwdriver', '2026-07-19', 101, 80, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 80'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 81', 'Description for job 81', 'bi-screwdriver', '2026-07-20', 101, 81, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 81'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 82', 'Description for job 82', 'bi-screwdriver', '2027-07-21', 101, 82, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 82'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 8101', 'Description for job 8101', 'bi-screwdriver', '2028-07-22', 101, 83, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 8101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 84', 'Description for job 84', 'bi-screwdriver', '2027-07-20', 101, 84, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 84'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 85', 'Description for job 85', 'bi-screwdriver', '2028-07-24', 101, 85, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 85'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 86', 'Description for job 86', 'bi-screwdriver', '2029-07-25', 101, 86, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 86'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 87', 'Description for job 87', 'bi-screwdriver', '2027-07-26', 101, 87, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 87'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 88', 'Description for job 88', 'bi-screwdriver', '2028-07-27', 101, 88, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 88'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 89', 'Description for job 89', 'bi-screwdriver', '2028-07-28', 101, 89, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 89'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 90', 'Description for job 90', 'bi-screwdriver', '2027-07-29', 101, 90, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 90'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 91', 'Description for job 91', 'bi-screwdriver', '2026-06-20', 101, 91, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 91'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 92', 'Description for job 92', 'bi-screwdriver', '2026-07-01', 101 ,92, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 92'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 9101', 'Description for job 9101', 'bi-screwdriver', '2026-07-02', 101,93, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 9101'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 94', 'Description for job 94', 'bi-screwdriver', '2026-07-20', 101,94, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 94'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 95', 'Description for job 95', 'bi-screwdriver', '2026-07-04', 101,95, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 95'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 96', 'Description for job 96', 'bi-screwdriver', '2026-07-05', 101,96, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 96'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 97', 'Description for job 97', 'bi-screwdriver', '2026-07-06', 101,97, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 97'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 98', 'Description for job 98', 'bi-screwdriver', '2026-07-07', 101,98, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 98'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 99', 'Description for job 99', 'bi-screwdriver', '2026-07-08', 101,99, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 99'
                    AND renovation_id = 101);

INSERT INTO job (name, description, icon_class, due_date, renovation_id, location_id, is_completed)
SELECT 'Job 100', 'Description for job 100', 'bi-screwdriver', '2027-07-09', 101,100, false
WHERE NOT EXISTS (SELECT 1
                  FROM job
                  WHERE name = 'Job 100'
                    AND renovation_id = 101);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 1'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 1'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 2'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 2'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 4'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 4'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 5'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 5'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 6'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 6'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 7'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 7'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 8'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 8'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 9'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 9'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 10'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 10'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 11'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 11'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 12'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 12'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 1101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 1101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 14'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 14'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 15'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 15'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 16'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 16'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 17'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 17'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 18'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 18'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 19'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 19'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 20'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 20'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 21'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 21'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 22'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 22'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 2101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 2101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 24'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 24'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 25'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 25'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 26'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 26'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 27'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 27'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 28'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 28'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 29'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 29'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 1010'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 1010'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 1011'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 1011'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 1012'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 1012'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 101101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 101101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 1014'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 1014'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 1015'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 1015'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 1016'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 1016'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 1017'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 1017'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 1018'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 1018'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 1019'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 1019'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 40'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 40'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 41'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 41'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 42'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 42'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 4101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 4101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 44'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 44'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 45'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 45'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 46'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 46'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 47'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 47'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 48'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 48'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 49'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 49'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 50'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 50'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 51'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 51'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 52'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 52'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 5101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 5101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 54'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 54'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 55'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 55'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 56'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 56'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 57'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 57'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 58'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 58'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 59'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 59'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 60'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 60'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 61'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 61'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 62'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 62'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 6101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 6101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 64'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 64'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 65'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 65'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 66'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 66'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 67'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 67'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 68'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 68'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 69'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 69'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 70'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 70'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 71'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 71'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 72'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 72'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 7101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 7101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 74'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 74'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 75'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 75'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 76'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 76'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 77'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 77'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 78'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 78'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 79'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 79'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 80'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 80'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 81'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 81'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 82'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 82'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 8101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 8101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 84'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 84'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 85'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 85'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 86'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 86'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 87'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 87'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 88'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 88'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 89'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 89'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 90'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 90'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 91'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 91'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 2
FROM job
WHERE job.name = 'Job 92'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 2);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 92'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 3
FROM job
WHERE job.name = 'Job 9101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 3);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 9101'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 4
FROM job
WHERE job.name = 'Job 94'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 4);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 94'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 5
FROM job
WHERE job.name = 'Job 95'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 5);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 95'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 6
FROM job
WHERE job.name = 'Job 96'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 6);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 96'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 7
FROM job
WHERE job.name = 'Job 97'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 7);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 97'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 8
FROM job
WHERE job.name = 'Job 98'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 8);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 98'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 9
FROM job
WHERE job.name = 'Job 99'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 9);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 99'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 10
FROM job
WHERE job.name = 'Job 100'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 10);

INSERT INTO job_room (job_id, room_id)
SELECT job.job_id, 1
FROM job
WHERE job.name = 'Job 100'
  AND job.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM job_room
                  WHERE job_id = job.job_id
                    AND room_id = 1);

-- MAKE ALL JOHNS JOBS POSTED
INSERT INTO job_posting (job_id, requested_people, point_value, total_stored_points)
SELECT j.job_id, 1, 50, 50
FROM job j
WHERE NOT EXISTS (
    SELECT 1 FROM job_posting jp WHERE jp.job_id = j.job_id
);

-- ADD JOHN AS POSTED JOB OWNER IN SUBSCRIPTION TABLE
INSERT INTO subscription (type, job_posting_id, user_id)
SELECT 'owner', jp.job_posting_id, 3
FROM job_posting jp
WHERE NOT EXISTS (
    SELECT 1
    FROM subscription s
    WHERE s.user_id = 3
      AND s.job_posting_id = jp.job_posting_id
      AND s.type = 'owner'
);