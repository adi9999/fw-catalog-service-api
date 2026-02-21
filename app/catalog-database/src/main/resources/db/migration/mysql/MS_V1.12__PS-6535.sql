UPDATE T_MODULE A,
    (SELECT
        ID
    FROM
        T_MODULE
    WHERE
        NAME = 'Coupon ML') B
SET
    A.NAME = 'VPC ML'
WHERE
    A.ID = B.ID;