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
       'This renovation record has 10 pages of tasks, 5 rooms, and 5 tags',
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

INSERT INTO tag (name)
SELECT 'Electrical'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Electrical');

INSERT INTO tags (renovation_id, tag_id)
SELECT 101, tag_id
FROM tag
WHERE name = 'Electrical'
  AND NOT EXISTS (SELECT 1 FROM tags t WHERE t.renovation_id = 101 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Plumbing'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Plumbing');

INSERT INTO tags (renovation_id, tag_id)
SELECT 101, tag_id
FROM tag
WHERE name = 'Plumbing'
  AND NOT EXISTS (SELECT 1 FROM tags t WHERE t.renovation_id = 101 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Painting'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Painting');

INSERT INTO tags (renovation_id, tag_id)
SELECT 101, tag_id
FROM tag
WHERE name = 'Painting'
  AND NOT EXISTS (SELECT 1 FROM tags t WHERE t.renovation_id = 101 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Flooring'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Flooring');

INSERT INTO tags (renovation_id, tag_id)
SELECT 101, tag_id
FROM tag
WHERE name = 'Flooring'
  AND NOT EXISTS (SELECT 1 FROM tags t WHERE t.renovation_id = 101 AND t.tag_id = tag.tag_id);

INSERT INTO tag (name)
SELECT 'Demolition'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Demolition');

INSERT INTO tags (renovation_id, tag_id)
SELECT 101, tag_id
FROM tag
WHERE name = 'Demolition'
  AND NOT EXISTS (SELECT 1 FROM tags t WHERE t.renovation_id = 101 AND t.tag_id = tag.tag_id);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1', 'Description for task 1', 'bi-screwdriver', '2025-06-20', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 2', 'Description for task 2', 'bi-screwdriver', '2025-07-01', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 2'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 101', 'Description for task 101', 'bi-screwdriver', '2025-07-02', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 4', 'Description for task 4', 'bi-screwdriver', '2025-07-0101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 4'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 5', 'Description for task 5', 'bi-screwdriver', '2025-07-04', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 5'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 6', 'Description for task 6', 'bi-screwdriver', '2025-07-05', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 6'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 7', 'Description for task 7', 'bi-screwdriver', '2025-07-06', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 7'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 8', 'Description for task 8', 'bi-screwdriver', '2025-07-07', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 8'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 9', 'Description for task 9', 'bi-screwdriver', '2025-07-08', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 9'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 10', 'Description for task 10', 'bi-screwdriver', '2025-07-09', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 10'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 11', 'Description for task 11', 'bi-screwdriver', '2025-07-10', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 11'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 12', 'Description for task 12', 'bi-screwdriver', '2025-07-11', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 12'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1101', 'Description for task 1101', 'bi-screwdriver', '2025-07-12', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 14', 'Description for task 14', 'bi-screwdriver', '2025-07-1101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 14'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 15', 'Description for task 15', 'bi-screwdriver', '2025-07-14', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 15'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 16', 'Description for task 16', 'bi-screwdriver', '2025-07-15', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 16'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 17', 'Description for task 17', 'bi-screwdriver', '2025-07-16', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 17'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 18', 'Description for task 18', 'bi-screwdriver', '2025-07-17', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 18'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 19', 'Description for task 19', 'bi-screwdriver', '2025-07-18', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 19'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 20', 'Description for task 20', 'bi-screwdriver', '2025-07-19', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 20'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 21', 'Description for task 21', 'bi-screwdriver', '2025-07-20', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 21'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 22', 'Description for task 22', 'bi-screwdriver', '2025-07-21', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 22'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 2101', 'Description for task 2101', 'bi-screwdriver', '2025-07-22', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 2101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 24', 'Description for task 24', 'bi-screwdriver', '2025-07-2101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 24'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 25', 'Description for task 25', 'bi-screwdriver', '2025-07-24', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 25'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 26', 'Description for task 26', 'bi-screwdriver', '2025-07-25', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 26'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 27', 'Description for task 27', 'bi-screwdriver', '2025-07-26', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 27'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 28', 'Description for task 28', 'bi-screwdriver', '2025-07-27', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 28'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 29', 'Description for task 29', 'bi-screwdriver', '2025-07-28', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 29'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1010', 'Description for task 1010', 'bi-screwdriver', '2025-07-29', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1010'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1011', 'Description for task 1011', 'bi-screwdriver', '2025-06-20', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1011'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1012', 'Description for task 1012', 'bi-screwdriver', '2025-07-01', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1012'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 101101', 'Description for task 101101', 'bi-screwdriver', '2025-07-02', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 101101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1014', 'Description for task 1014', 'bi-screwdriver', '2025-07-0101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1014'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1015', 'Description for task 1015', 'bi-screwdriver', '2025-07-04', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1015'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1016', 'Description for task 1016', 'bi-screwdriver', '2025-07-05', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1016'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1017', 'Description for task 1017', 'bi-screwdriver', '2025-07-06', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1017'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1018', 'Description for task 1018', 'bi-screwdriver', '2025-07-07', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1018'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1019', 'Description for task 1019', 'bi-screwdriver', '2025-07-08', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 1019'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 40', 'Description for task 40', 'bi-screwdriver', '2025-07-09', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 40'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 41', 'Description for task 41', 'bi-screwdriver', '2025-07-10', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 41'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 42', 'Description for task 42', 'bi-screwdriver', '2025-07-11', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 42'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 4101', 'Description for task 4101', 'bi-screwdriver', '2025-07-12', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 4101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 44', 'Description for task 44', 'bi-screwdriver', '2025-07-1101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 44'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 45', 'Description for task 45', 'bi-screwdriver', '2025-07-14', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 45'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 46', 'Description for task 46', 'bi-screwdriver', '2025-07-15', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 46'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 47', 'Description for task 47', 'bi-screwdriver', '2025-07-16', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 47'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 48', 'Description for task 48', 'bi-screwdriver', '2025-07-17', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 48'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 49', 'Description for task 49', 'bi-screwdriver', '2025-07-18', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 49'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 50', 'Description for task 50', 'bi-screwdriver', '2025-07-19', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 50'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 51', 'Description for task 51', 'bi-screwdriver', '2025-07-20', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 51'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 52', 'Description for task 52', 'bi-screwdriver', '2025-07-21', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 52'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 5101', 'Description for task 5101', 'bi-screwdriver', '2025-07-22', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 5101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 54', 'Description for task 54', 'bi-screwdriver', '2025-07-2101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 54'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 55', 'Description for task 55', 'bi-screwdriver', '2025-07-24', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 55'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 56', 'Description for task 56', 'bi-screwdriver', '2025-07-25', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 56'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 57', 'Description for task 57', 'bi-screwdriver', '2025-07-26', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 57'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 58', 'Description for task 58', 'bi-screwdriver', '2025-07-27', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 58'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 59', 'Description for task 59', 'bi-screwdriver', '2025-07-28', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 59'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 60', 'Description for task 60', 'bi-screwdriver', '2025-07-29', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 60'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 61', 'Description for task 61', 'bi-screwdriver', '2025-06-20', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 61'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 62', 'Description for task 62', 'bi-screwdriver', '2025-07-01', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 62'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 6101', 'Description for task 6101', 'bi-screwdriver', '2025-07-02', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 6101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 64', 'Description for task 64', 'bi-screwdriver', '2025-07-0101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 64'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 65', 'Description for task 65', 'bi-screwdriver', '2025-07-04', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 65'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 66', 'Description for task 66', 'bi-screwdriver', '2025-07-05', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 66'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 67', 'Description for task 67', 'bi-screwdriver', '2025-07-06', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 67'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 68', 'Description for task 68', 'bi-screwdriver', '2025-07-07', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 68'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 69', 'Description for task 69', 'bi-screwdriver', '2025-07-08', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 69'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 70', 'Description for task 70', 'bi-screwdriver', '2025-07-09', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 70'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 71', 'Description for task 71', 'bi-screwdriver', '2025-07-10', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 71'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 72', 'Description for task 72', 'bi-screwdriver', '2025-07-11', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 72'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 7101', 'Description for task 7101', 'bi-screwdriver', '2025-07-12', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 7101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 74', 'Description for task 74', 'bi-screwdriver', '2025-07-1101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 74'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 75', 'Description for task 75', 'bi-screwdriver', '2025-07-14', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 75'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 76', 'Description for task 76', 'bi-screwdriver', '2025-07-15', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 76'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 77', 'Description for task 77', 'bi-screwdriver', '2025-07-16', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 77'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 78', 'Description for task 78', 'bi-screwdriver', '2025-07-17', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 78'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 79', 'Description for task 79', 'bi-screwdriver', '2025-07-18', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 79'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 80', 'Description for task 80', 'bi-screwdriver', '2025-07-19', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 80'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 81', 'Description for task 81', 'bi-screwdriver', '2025-07-20', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 81'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 82', 'Description for task 82', 'bi-screwdriver', '2025-07-21', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 82'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 8101', 'Description for task 8101', 'bi-screwdriver', '2025-07-22', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 8101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 84', 'Description for task 84', 'bi-screwdriver', '2025-07-2101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 84'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 85', 'Description for task 85', 'bi-screwdriver', '2025-07-24', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 85'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 86', 'Description for task 86', 'bi-screwdriver', '2025-07-25', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 86'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 87', 'Description for task 87', 'bi-screwdriver', '2025-07-26', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 87'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 88', 'Description for task 88', 'bi-screwdriver', '2025-07-27', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 88'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 89', 'Description for task 89', 'bi-screwdriver', '2025-07-28', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 89'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 90', 'Description for task 90', 'bi-screwdriver', '2025-07-29', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 90'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 91', 'Description for task 91', 'bi-screwdriver', '2025-06-20', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 91'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 92', 'Description for task 92', 'bi-screwdriver', '2025-07-01', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 92'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 9101', 'Description for task 9101', 'bi-screwdriver', '2025-07-02', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 9101'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 94', 'Description for task 94', 'bi-screwdriver', '2025-07-0101', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 94'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 95', 'Description for task 95', 'bi-screwdriver', '2025-07-04', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 95'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 96', 'Description for task 96', 'bi-screwdriver', '2025-07-05', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 96'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 97', 'Description for task 97', 'bi-screwdriver', '2025-07-06', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 97'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 98', 'Description for task 98', 'bi-screwdriver', '2025-07-07', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 98'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 99', 'Description for task 99', 'bi-screwdriver', '2025-07-08', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 99'
                    AND renovation_id = 101);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 100', 'Description for task 100', 'bi-screwdriver', '2025-07-09', 101
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE name = 'Task 100'
                    AND renovation_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 1'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 1'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 2'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 2'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 4'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 4'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 5'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 5'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 6'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 6'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 7'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 7'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 8'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 8'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 9'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 9'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 10'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 10'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 11'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 11'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 12'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 12'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 1101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 1101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 14'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 14'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 15'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 15'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 16'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 16'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 17'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 17'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 18'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 18'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 19'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 19'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 20'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 20'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 21'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 21'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 22'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 22'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 2101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 2101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 24'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 24'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 25'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 25'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 26'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 26'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 27'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 27'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 28'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 28'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 29'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 29'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 1010'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 1010'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 1011'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 1011'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 1012'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 1012'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 101101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 101101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 1014'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 1014'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 1015'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 1015'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 1016'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 1016'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 1017'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 1017'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 1018'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 1018'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 1019'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 1019'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 40'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 40'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 41'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 41'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 42'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 42'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 4101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 4101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 44'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 44'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 45'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 45'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 46'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 46'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 47'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 47'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 48'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 48'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 49'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 49'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 50'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 50'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 51'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 51'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 52'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 52'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 5101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 5101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 54'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 54'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 55'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 55'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 56'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 56'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 57'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 57'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 58'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 58'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 59'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 59'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 60'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 60'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 61'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 61'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 62'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 62'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 6101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 6101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 64'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 64'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 65'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 65'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 66'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 66'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 67'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 67'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 68'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 68'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 69'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 69'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 70'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 70'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 71'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 71'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 72'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 72'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 7101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 7101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 74'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 74'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 75'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 75'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 76'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 76'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 77'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 77'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 78'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 78'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 79'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 79'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 80'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 80'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 81'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 81'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 82'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 82'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 8101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 8101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 84'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 84'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 85'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 85'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 86'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 86'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 87'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 87'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 88'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 88'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 89'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 89'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 90'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 90'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 91'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 91'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 2
FROM task
WHERE task.name = 'Task 92'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 2);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 92'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 101
FROM task
WHERE task.name = 'Task 9101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 101);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 9101'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 4
FROM task
WHERE task.name = 'Task 94'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 4);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 94'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 5
FROM task
WHERE task.name = 'Task 95'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 5);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 95'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 6
FROM task
WHERE task.name = 'Task 96'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 6);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 96'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 7
FROM task
WHERE task.name = 'Task 97'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 7);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 97'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 8
FROM task
WHERE task.name = 'Task 98'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 8);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 98'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 9
FROM task
WHERE task.name = 'Task 99'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 9);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 99'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 10
FROM task
WHERE task.name = 'Task 100'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 10);

INSERT INTO task_room (task_id, room_id)
SELECT task.task_id, 1
FROM task
WHERE task.name = 'Task 100'
  AND task.renovation_id = 101
  AND NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = task.task_id
                    AND room_id = 1);
