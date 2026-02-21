delimiter $$

drop procedure if exists SP_GET_AUTOMATED_CASES;$$
CREATE PROCEDURE `SP_GET_AUTOMATED_CASES`(
  IN BUSINESS_UNIT_ID   BIGINT(20),
  IN ASIN_ID            TEXT,
  IN ORDERING_ATTRIBUTE VARCHAR(255),
  IN ORDER_ASC          BOOLEAN,
  IN LIMIT_FACTOR       INT,
  IN OFFSET_FACTOR      INT,
  OUT TOTAL_COUNT		BIGINT(20)
)
BEGIN

    DECLARE AUTOMATED_CASE_QUERY TEXT DEFAULT NULL;

    IF (ORDERING_ATTRIBUTE = 'caseType') THEN
    SET ORDERING_ATTRIBUTE = 'TYPE';
    END IF;

    IF (ORDERING_ATTRIBUTE = 'asin') THEN
    SET ORDERING_ATTRIBUTE = 'ASIN';
    END IF;

    SET @AUTOMATED_CASE_QUERY = CONCAT("TAC.ID,TCT.ID AS CaseTypeID,TCT.TYPE,TAC.ASIN_ID, TA.ASIN,TCT.LANGUAGE, TAC.CADENCE,TAC.IS_ACTIVE,
                TAC.SUBMITTED_CASE_COUNT, TAC.LAST_SUBMITTED_TIME, TAC.RESOLVE_CASE_COUNT, TAC.LAST_RESOLVED_TIME,
                TCOD.OTHER_DETAILS, TAC.CREATED_ON
                from T_AUTOMATED_CASES TAC
                inner join T_ASIN TA on TAC.ASIN_ID = TA.ID
                inner join T_CASE_TYPE TCT on TAC.CASE_TYPE_ID = TCT.ID
                inner join T_BUSINESS_UNIT_CLIENT_ACCOUNT TBUCA on TBUCA.CLIENT_ACCOUNT_ID = TA.client_account_id
                left join (
                            select TD.ASIN_ID, TD.OTHER_DETAILS, result.CASE_TYPE_ID
                            from T_CASE_OTHER_DETAILS TD
                            join (
                                select TCOD.ASIN_ID, TCLD.CASE_TYPE_ID, max(TCOD.CREATED_ON) CREATED_ON
                                from T_CASE_OTHER_DETAILS TCOD
                                join T_ASIN_SEGMENTATION_DETAIL TASD on TCOD.ASIN_ID = TASD.ASIN_ID
                                join T_ASIN_SEGMENTATION_VALUE TASV on TASD.ASIN_SEGMENTATION_VALUE_ID = TASV.ID
                                join T_ASIN_SEGMENTATION_TYPE TAST on TAST.ID = TASV.ASIN_SEGMENTATION_TYPE_ID
                                join T_CASE_LANGUAGE_DETAIL TCLD on TCLD.ID = TCOD.CASE_LANGUAGE_DETAIL_ID AND TCLD.BUSINESS_UNIT_ID = TAST.BUSINESS_UNIT_ID
                                WHERE TAST.BUSINESS_UNIT_ID = " , BUSINESS_UNIT_ID,
                                concat(" and TASD.IS_DELETED = 'N' and TASD.IS_ACTIVE = 'Y'
                                and TASV.IS_ACTIVE = 'Y' and TASV.IS_DELETED = 'N'
                                and TAST.IS_DELETED = 'N' and TAST.IS_ACTIVE = 'Y'
                                group by TCOD.ASIN_ID
                            )result ON result.ASIN_ID = TD.ASIN_ID and result.CREATED_ON = TD.CREATED_ON
                )TCOD on TCOD.ASIN_ID = TAC.ASIN_ID AND TCOD.CASE_TYPE_ID = TAC.CASE_TYPE_ID
                where TA.is_active = 'Y' and TA.is_deleted = 'N' AND BUSINESS_UNIT_ID = ",      BUSINESS_UNIT_ID));

    IF (ASIN_ID <> '')
      THEN
      SET @AUTOMATED_CASE_QUERY = CONCAT(@AUTOMATED_CASE_QUERY, " AND TAC.ASIN_ID IN (", ASIN_ID, ")");
    END IF;


          SET @FINAL_QUERY = CONCAT(
            "SELECT SQL_CALC_FOUND_ROWS A.* \nFROM (\n",
            CONCAT("SELECT ", @AUTOMATED_CASE_QUERY), "\n) AS A");


      SET @FINAL_QUERY = CONCAT(@FINAL_QUERY, "\nORDER BY ", ORDERING_ATTRIBUTE, " IS NULL, IF(TRIM(", ORDERING_ATTRIBUTE, ") = '', NULL, ", ORDERING_ATTRIBUTE, ") IS NULL, ", ORDERING_ATTRIBUTE);
      IF (ORDER_ASC = TRUE)
      THEN
        SET @FINAL_QUERY = CONCAT(@FINAL_QUERY, " ASC ");
      ELSE
        SET @FINAL_QUERY = CONCAT(@FINAL_QUERY, " DESC ");
      END IF;


    SET @FINAL_QUERY = CONCAT(@FINAL_QUERY, "\nLIMIT ", LIMIT_FACTOR, " OFFSET ", OFFSET_FACTOR, ";");


    PREPARE STATEMENT FROM @FINAL_QUERY;
    EXECUTE STATEMENT;
    DEALLOCATE PREPARE STATEMENT;


    SET TOTAL_COUNT = (SELECT FOUND_ROWS());


  END
;