INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #1',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-06-30 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #1');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #2',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-06-29 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #2');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #3',
       'Install new flooring and repaint the living room',
       '2025-06-28 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #3');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #4',
       'Finish the basement with insulation and new lighting',
       '2025-06-27 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #4');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #5',
       'Turn attic space into a guest bedroom with skylights',
       '2025-06-26 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #5');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #6',
       'Create a multi-functional garage space with storage',
       '2025-06-25 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #6');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #7', 'Expand master bedroom with a walk-in closet', '2025-06-24 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #7');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #8', 'Rebuild the outdoor deck with composite materials', '2025-06-23 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #8');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #9', 'Design a productive and aesthetic home office', '2025-06-22 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #9');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #10',
       'Upgrade laundry area with better plumbing and counters',
       '2025-06-21 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #10');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #11',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-06-20 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #11');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #12',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-06-19 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #12');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #13',
       'Install new flooring and repaint the living room',
       '2025-06-18 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #13');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #14',
       'Finish the basement with insulation and new lighting',
       '2025-06-17 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #14');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #15',
       'Turn attic space into a guest bedroom with skylights',
       '2025-06-16 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #15');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #16',
       'Create a multi-functional garage space with storage',
       '2025-06-15 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #16');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #17', 'Expand master bedroom with a walk-in closet', '2025-06-14 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #17');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #18', 'Rebuild the outdoor deck with composite materials', '2025-06-13 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #18');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #19', 'Design a productive and aesthetic home office', '2025-06-12 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #19');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #20',
       'Upgrade laundry area with better plumbing and counters',
       '2025-06-11 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #20');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #21',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-06-10 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #21');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #22',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-06-09 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #22');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #23',
       'Install new flooring and repaint the living room',
       '2025-06-08 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #23');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #24',
       'Finish the basement with insulation and new lighting',
       '2025-06-07 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #24');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #25',
       'Turn attic space into a guest bedroom with skylights',
       '2025-06-06 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #25');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #26',
       'Create a multi-functional garage space with storage',
       '2025-06-05 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #26');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #27', 'Expand master bedroom with a walk-in closet', '2025-06-04 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #27');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #28', 'Rebuild the outdoor deck with composite materials', '2025-06-03 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #28');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #29', 'Design a productive and aesthetic home office', '2025-06-02 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #29');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #30',
       'Upgrade laundry area with better plumbing and counters',
       '2025-06-01 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #30');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #31',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-31 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #31');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #32',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-05-30 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #32');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #33',
       'Install new flooring and repaint the living room',
       '2025-05-29 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #33');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #34',
       'Finish the basement with insulation and new lighting',
       '2025-05-28 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #34');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #35',
       'Turn attic space into a guest bedroom with skylights',
       '2025-05-27 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #35');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #36',
       'Create a multi-functional garage space with storage',
       '2025-05-26 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #36');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #37', 'Expand master bedroom with a walk-in closet', '2025-05-25 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #37');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #38', 'Rebuild the outdoor deck with composite materials', '2025-05-24 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #38');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #39', 'Design a productive and aesthetic home office', '2025-05-23 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #39');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #40',
       'Upgrade laundry area with better plumbing and counters',
       '2025-05-22 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #40');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #41',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-21 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #41');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #42',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-05-20 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #42');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #43',
       'Install new flooring and repaint the living room',
       '2025-05-19 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #43');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #44',
       'Finish the basement with insulation and new lighting',
       '2025-05-18 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #44');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #45',
       'Turn attic space into a guest bedroom with skylights',
       '2025-05-17 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #45');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #46',
       'Create a multi-functional garage space with storage',
       '2025-05-16 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #46');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #47', 'Expand master bedroom with a walk-in closet', '2025-05-15 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #47');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #48', 'Rebuild the outdoor deck with composite materials', '2025-05-14 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #48');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #49', 'Design a productive and aesthetic home office', '2025-05-13 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #49');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #50',
       'Upgrade laundry area with better plumbing and counters',
       '2025-05-12 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #50');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #51',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-11 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #51');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #52',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-05-10 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #52');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #53',
       'Install new flooring and repaint the living room',
       '2025-05-09 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #53');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #54',
       'Finish the basement with insulation and new lighting',
       '2025-05-08 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #54');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #55',
       'Turn attic space into a guest bedroom with skylights',
       '2025-05-07 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #55');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #56',
       'Create a multi-functional garage space with storage',
       '2025-05-06 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #56');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #57', 'Expand master bedroom with a walk-in closet', '2025-05-05 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #57');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #58', 'Rebuild the outdoor deck with composite materials', '2025-05-04 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #58');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #59', 'Design a productive and aesthetic home office', '2025-05-03 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #59');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #60',
       'Upgrade laundry area with better plumbing and counters',
       '2025-05-02 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #60');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #61',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-05-01 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #61');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #62',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-04-30 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #62');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #63',
       'Install new flooring and repaint the living room',
       '2025-04-29 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #63');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #64',
       'Finish the basement with insulation and new lighting',
       '2025-04-28 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #64');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #65',
       'Turn attic space into a guest bedroom with skylights',
       '2025-04-27 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #65');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #66',
       'Create a multi-functional garage space with storage',
       '2025-04-26 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #66');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #67', 'Expand master bedroom with a walk-in closet', '2025-04-25 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #67');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #68', 'Rebuild the outdoor deck with composite materials', '2025-04-24 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #68');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #69', 'Design a productive and aesthetic home office', '2025-04-23 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #69');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #70',
       'Upgrade laundry area with better plumbing and counters',
       '2025-04-22 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #70');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #71',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-04-21 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #71');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #72',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-04-20 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #72');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #73',
       'Install new flooring and repaint the living room',
       '2025-04-19 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #73');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #74',
       'Finish the basement with insulation and new lighting',
       '2025-04-18 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #74');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #75',
       'Turn attic space into a guest bedroom with skylights',
       '2025-04-17 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #75');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #76',
       'Create a multi-functional garage space with storage',
       '2025-04-16 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #76');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #77', 'Expand master bedroom with a walk-in closet', '2025-04-15 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #77');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #78', 'Rebuild the outdoor deck with composite materials', '2025-04-14 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #78');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #79', 'Design a productive and aesthetic home office', '2025-04-13 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #79');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #80',
       'Upgrade laundry area with better plumbing and counters',
       '2025-04-12 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #80');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #81',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-04-11 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #81');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #82',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-04-10 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #82');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #83',
       'Install new flooring and repaint the living room',
       '2025-04-09 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #83');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #84',
       'Finish the basement with insulation and new lighting',
       '2025-04-08 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #84');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #85',
       'Turn attic space into a guest bedroom with skylights',
       '2025-04-07 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #85');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #86',
       'Create a multi-functional garage space with storage',
       '2025-04-06 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #86');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #87', 'Expand master bedroom with a walk-in closet', '2025-04-05 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #87');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #88', 'Rebuild the outdoor deck with composite materials', '2025-04-04 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #88');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #89', 'Design a productive and aesthetic home office', '2025-04-03 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #89');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #90',
       'Upgrade laundry area with better plumbing and counters',
       '2025-04-02 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #90');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Kitchen Renovation #91',
       'Modernize the kitchen with new cabinets and appliances',
       '2025-04-01 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Kitchen Renovation #91');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bathroom Upgrade #92',
       'Upgrade fixtures and add new tiles in the bathroom',
       '2025-03-31 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bathroom Upgrade #92');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Living Room Makeover #93',
       'Install new flooring and repaint the living room',
       '2025-03-30 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Living Room Makeover #93');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Basement Finishing #94',
       'Finish the basement with insulation and new lighting',
       '2025-03-29 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Basement Finishing #94');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Attic Remodel #95',
       'Turn attic space into a guest bedroom with skylights',
       '2025-03-28 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Attic Remodel #95');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Garage Transformation #96',
       'Create a multi-functional garage space with storage',
       '2025-03-27 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Garage Transformation #96');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Bedroom Expansion #97', 'Expand master bedroom with a walk-in closet', '2025-03-26 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Bedroom Expansion #97');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Deck Rebuild #98', 'Rebuild the outdoor deck with composite materials', '2025-03-25 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Deck Rebuild #98');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Home Office Setup #99', 'Design a productive and aesthetic home office', '2025-03-24 03:10:24', 2863, true, NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Home Office Setup #99');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Laundry Room Renovation #100',
       'Upgrade laundry area with better plumbing and counters',
       '2025-03-23 03:10:24',
       2863,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2863 AND name = 'Laundry Room Renovation #100');

INSERT INTO renovation_record (name, description, created_time_stamp, user_id, is_public, location_id)
SELECT 'Full Renovation Record',
       'This renovation record has 10 pages of tasks, 5 rooms, and 5 tags',
       '2025-03-23 03:10:24',
       2865,
       true,
       NULL
WHERE NOT EXISTS (SELECT 1 FROM renovation_record WHERE user_id = 2865 AND name = 'Full Renovation Record');



INSERT INTO room (name, renovation_id)
SELECT 'Kitchen', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Kitchen' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Bathroom', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Bathroom' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Living Room', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Living Room' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Bedroom', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Bedroom' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Garage', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Garage' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Attic', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Attic' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Basement', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Basement' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Office', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Office' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Dining Room', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Dining Room' AND renovation_id = 345);

INSERT INTO room (name, renovation_id)
SELECT 'Laundry Room', 345
WHERE NOT EXISTS (SELECT 1
                  FROM room
                  WHERE name = 'Laundry Room' AND renovation_id = 345);

INSERT INTO tag (name)
SELECT 'Electrical'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Electrical');

INSERT INTO tag (name)
SELECT 'Plumbing'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Plumbing');

INSERT INTO tag (name)
SELECT 'Painting'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Painting');

INSERT INTO tag (name)
SELECT 'Flooring'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Flooring');

INSERT INTO tag (name)
SELECT 'Demolition'
WHERE NOT EXISTS (SELECT 1
                  FROM tag
                  WHERE name = 'Demolition');

INSERT INTO tags (renovation_id, tag_id)
SELECT 345, 23
WHERE NOT EXISTS (SELECT 1
                  FROM tags
                  WHERE renovation_id = 345 AND tag_id = 23);

INSERT INTO tags (renovation_id, tag_id)
SELECT 345, 24
WHERE NOT EXISTS (SELECT 1
                  FROM tags
                  WHERE renovation_id = 345 AND tag_id = 24);

INSERT INTO tags (renovation_id, tag_id)
SELECT 345, 25
WHERE NOT EXISTS (SELECT 1
                  FROM tags
                  WHERE renovation_id = 345 AND tag_id = 25);

INSERT INTO tags (renovation_id, tag_id)
SELECT 345, 26
WHERE NOT EXISTS (SELECT 1
                  FROM tags
                  WHERE renovation_id = 345 AND tag_id = 26);

INSERT INTO tags (renovation_id, tag_id)
SELECT 345, 27
WHERE NOT EXISTS (SELECT 1
                  FROM tags
                  WHERE renovation_id = 345 AND tag_id = 27);

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 1',
       'Auto-generated task number 1',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-06-30',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 1');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 2',
       'Auto-generated task number 2',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-01',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 2');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 3',
       'Auto-generated task number 3',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-02',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 3');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 4',
       'Auto-generated task number 4',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-03',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 4');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 5',
       'Auto-generated task number 5',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-04',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 5');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 6',
       'Auto-generated task number 6',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-05',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 6');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 7',
       'Auto-generated task number 7',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-06',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 7');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 8',
       'Auto-generated task number 8',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-07',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 8');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 9',
       'Auto-generated task number 9',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-08',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 9');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 10',
       'Auto-generated task number 10',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-09',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 10');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 11',
       'Auto-generated task number 11',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-10',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 11');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 12',
       'Auto-generated task number 12',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-11',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 12');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 13',
       'Auto-generated task number 13',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-12',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 13');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 14',
       'Auto-generated task number 14',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-13',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 14');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 15',
       'Auto-generated task number 15',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-14',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 15');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 16',
       'Auto-generated task number 16',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-15',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 16');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 17',
       'Auto-generated task number 17',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-16',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 17');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 18',
       'Auto-generated task number 18',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-17',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 18');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 19',
       'Auto-generated task number 19',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-18',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 19');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 20',
       'Auto-generated task number 20',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-19',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 20');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 21',
       'Auto-generated task number 21',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-20',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 21');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 22',
       'Auto-generated task number 22',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-21',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 22');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 23',
       'Auto-generated task number 23',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-22',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 23');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 24',
       'Auto-generated task number 24',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-23',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 24');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 25',
       'Auto-generated task number 25',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-24',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 25');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 26',
       'Auto-generated task number 26',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-25',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 26');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 27',
       'Auto-generated task number 27',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-26',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 27');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 28',
       'Auto-generated task number 28',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-27',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 28');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 29',
       'Auto-generated task number 29',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-28',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 29');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 30',
       'Auto-generated task number 30',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-29',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 30');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 31',
       'Auto-generated task number 31',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-30',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 31');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 32',
       'Auto-generated task number 32',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-07-31',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 32');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 33',
       'Auto-generated task number 33',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-01',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 33');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 34',
       'Auto-generated task number 34',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-02',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 34');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 35',
       'Auto-generated task number 35',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-03',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 35');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 36',
       'Auto-generated task number 36',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-04',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 36');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 37',
       'Auto-generated task number 37',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-05',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 37');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 38',
       'Auto-generated task number 38',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-06',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 38');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 39',
       'Auto-generated task number 39',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-07',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 39');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 40',
       'Auto-generated task number 40',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-08',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 40');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 41',
       'Auto-generated task number 41',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-09',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 41');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 42',
       'Auto-generated task number 42',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-10',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 42');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 43',
       'Auto-generated task number 43',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-11',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 43');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 44',
       'Auto-generated task number 44',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-12',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 44');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 45',
       'Auto-generated task number 45',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-13',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 45');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 46',
       'Auto-generated task number 46',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-14',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 46');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 47',
       'Auto-generated task number 47',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-15',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 47');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 48',
       'Auto-generated task number 48',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-16',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 48');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 49',
       'Auto-generated task number 49',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-17',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 49');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 50',
       'Auto-generated task number 50',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-18',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 50');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 51',
       'Auto-generated task number 51',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-19',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 51');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 52',
       'Auto-generated task number 52',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-20',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 52');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 53',
       'Auto-generated task number 53',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-21',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 53');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 54',
       'Auto-generated task number 54',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-22',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 54');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 55',
       'Auto-generated task number 55',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-23',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 55');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 56',
       'Auto-generated task number 56',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-24',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 56');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 57',
       'Auto-generated task number 57',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-25',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 57');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 58',
       'Auto-generated task number 58',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-26',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 58');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 59',
       'Auto-generated task number 59',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-27',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 59');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 60',
       'Auto-generated task number 60',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-28',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 60');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 61',
       'Auto-generated task number 61',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-29',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 61');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 62',
       'Auto-generated task number 62',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-30',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 62');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 63',
       'Auto-generated task number 63',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-08-31',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 63');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 64',
       'Auto-generated task number 64',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-01',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 64');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 65',
       'Auto-generated task number 65',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-02',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 65');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 66',
       'Auto-generated task number 66',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-03',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 66');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 67',
       'Auto-generated task number 67',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-04',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 67');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 68',
       'Auto-generated task number 68',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-05',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 68');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 69',
       'Auto-generated task number 69',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-06',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 69');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 70',
       'Auto-generated task number 70',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-07',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 70');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 71',
       'Auto-generated task number 71',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-08',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 71');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 72',
       'Auto-generated task number 72',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-09',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 72');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 73',
       'Auto-generated task number 73',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-10',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 73');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 74',
       'Auto-generated task number 74',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-11',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 74');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 75',
       'Auto-generated task number 75',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-12',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 75');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 76',
       'Auto-generated task number 76',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-13',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 76');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 77',
       'Auto-generated task number 77',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-14',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 77');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 78',
       'Auto-generated task number 78',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-15',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 78');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 79',
       'Auto-generated task number 79',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-16',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 79');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 80',
       'Auto-generated task number 80',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-17',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 80');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 81',
       'Auto-generated task number 81',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-18',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 81');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 82',
       'Auto-generated task number 82',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-19',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 82');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 83',
       'Auto-generated task number 83',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-20',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 83');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 84',
       'Auto-generated task number 84',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-21',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 84');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 85',
       'Auto-generated task number 85',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-22',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 85');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 86',
       'Auto-generated task number 86',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-23',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 86');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 87',
       'Auto-generated task number 87',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-24',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 87');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 88',
       'Auto-generated task number 88',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-25',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 88');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 89',
       'Auto-generated task number 89',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-26',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 89');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 90',
       'Auto-generated task number 90',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-27',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 90');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 91',
       'Auto-generated task number 91',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-28',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 91');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 92',
       'Auto-generated task number 92',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-29',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 92');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 93',
       'Auto-generated task number 93',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-09-30',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 93');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 94',
       'Auto-generated task number 94',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-10-01',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 94');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 95',
       'Auto-generated task number 95',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-10-02',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 95');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 96',
       'Auto-generated task number 96',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-10-03',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 96');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 97',
       'Auto-generated task number 97',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-10-04',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 97');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 98',
       'Auto-generated task number 98',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-10-05',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 98');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 99',
       'Auto-generated task number 99',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-10-06',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 99');

INSERT INTO task (name, description, icon_class, due_date, renovation_id)
SELECT 'Task 100',
       'Auto-generated task number 100',
       'Can you prove the truth of those who have reached paradise? ',
       '2027-10-07',
       345
WHERE NOT EXISTS (SELECT 1
                  FROM task
                  WHERE renovation_id = 345 AND name = 'Task 100');

INSERT INTO task_room (task_id, room_id)
SELECT 119, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 119 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 119, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 119 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 120, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 120 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 121, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 121 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 122, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 122 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 123, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 123 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 123, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 123 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 124, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 124 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 125, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 125 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 125, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 125 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 125, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 125 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 126, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 126 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 126, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 126 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 126, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 126 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 127, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 127 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 128, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 128 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 128, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 128 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 129, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 129 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 129, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 129 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 130, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 130 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 131, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 131 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 131, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 131 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 132, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 132 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 132, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 132 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 133, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 133 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 134, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 134 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 134, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 134 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 134, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 134 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 135, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 135 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 135, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 135 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 136, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 136 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 136, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 136 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 137, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 137 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 138, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 138 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 138, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 138 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 138, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 138 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 139, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 139 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 140, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 140 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 141, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 141 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 141, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 141 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 142, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 142 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 143, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 143 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 143, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 143 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 144, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 144 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 145, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 145 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 146, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 146 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 147, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 147 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 147, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 147 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 147, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 147 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 148, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 148 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 148, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 148 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 148, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 148 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 149, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 149 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 149, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 149 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 150, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 150 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 151, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 151 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 151, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 151 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 151, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 151 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 152, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 152 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 152, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 152 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 152, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 152 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 153, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 153 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 153, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 153 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 153, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 153 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 154, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 154 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 154, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 154 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 154, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 154 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 155, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 155 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 155, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 155 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 156, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 156 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 157, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 157 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 157, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 157 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 158, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 158 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 158, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 158 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 158, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 158 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 159, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 159 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 160, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 160 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 160, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 160 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 161, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 161 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 161, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 161 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 161, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 161 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 162, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 162 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 162, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 162 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 163, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 163 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 163, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 163 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 164, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 164 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 165, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 165 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 165, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 165 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 166, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 166 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 167, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 167 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 167, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 167 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 168, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 168 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 169, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 169 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 169, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 169 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 170, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 170 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 171, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 171 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 172, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 172 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 172, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 172 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 172, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 172 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 173, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 173 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 174, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 174 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 174, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 174 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 174, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 174 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 175, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 175 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 175, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 175 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 175, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 175 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 176, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 176 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 177, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 177 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 177, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 177 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 177, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 177 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 178, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 178 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 179, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 179 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 179, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 179 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 179, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 179 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 180, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 180 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 181, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 181 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 181, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 181 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 182, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 182 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 183, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 183 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 183, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 183 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 183, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 183 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 184, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 184 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 184, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 184 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 184, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 184 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 185, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 185 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 186, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 186 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 186, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 186 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 187, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 187 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 187, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 187 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 188, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 188 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 188, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 188 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 189, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 189 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 189, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 189 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 189, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 189 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 190, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 190 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 190, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 190 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 191, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 191 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 191, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 191 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 192, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 192 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 192, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 192 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 192, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 192 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 193, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 193 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 193, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 193 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 193, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 193 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 194, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 194 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 194, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 194 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 194, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 194 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 195, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 195 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 195, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 195 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 195, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 195 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 196, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 196 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 196, 588
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 196 AND room_id = 588);

INSERT INTO task_room (task_id, room_id)
SELECT 196, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 196 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 197, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 197 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 197, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 197 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 197, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 197 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 198, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 198 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 199, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 199 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 199, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 199 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 200, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 200 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 200, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 200 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 201, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 201 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 201, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 201 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 202, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 202 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 202, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 202 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 202, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 202 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 203, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 203 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 203, 586
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 203 AND room_id = 586);

INSERT INTO task_room (task_id, room_id)
SELECT 204, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 204 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 204, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 204 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 204, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 204 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 205, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 205 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 205, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 205 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 205, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 205 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 206, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 206 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 206, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 206 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 207, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 207 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 207, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 207 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 208, 582
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 208 AND room_id = 582);

INSERT INTO task_room (task_id, room_id)
SELECT 209, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 209 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 209, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 209 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 209, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 209 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 210, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 210 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 211, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 211 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 212, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 212 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 213, 584
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 213 AND room_id = 584);

INSERT INTO task_room (task_id, room_id)
SELECT 214, 581
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 214 AND room_id = 581);

INSERT INTO task_room (task_id, room_id)
SELECT 214, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 214 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 215, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 215 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 215, 585
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 215 AND room_id = 585);

INSERT INTO task_room (task_id, room_id)
SELECT 216, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 216 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 216, 583
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 216 AND room_id = 583);

INSERT INTO task_room (task_id, room_id)
SELECT 216, 580
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 216 AND room_id = 580);

INSERT INTO task_room (task_id, room_id)
SELECT 217, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 217 AND room_id = 587);

INSERT INTO task_room (task_id, room_id)
SELECT 218, 579
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 218 AND room_id = 579);

INSERT INTO task_room (task_id, room_id)
SELECT 218, 587
WHERE NOT EXISTS (SELECT 1
                  FROM task_room
                  WHERE task_id = 218 AND room_id = 587);