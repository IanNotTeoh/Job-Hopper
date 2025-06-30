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
