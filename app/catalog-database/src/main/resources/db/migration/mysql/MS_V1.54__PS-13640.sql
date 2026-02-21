update T_CASE_TYPE
set TYPE = 'Automatic Submission - Suppressed Buy Box'
where TYPE = 'Automatic Submission - Lost Buy Box' and CASE_GROUP_ID = 9;