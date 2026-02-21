package com.flywheel.catalog.api.model.poandinventorytracker;

import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public class PoGridModel {

    private List<PoGridFieldModel> rowValue;

    private List<SegmentationDetailFragmentModel> segmentationDetailFragments;

	private PoGridModel() {
	};
    
    private PoGridModel (ResultSet resultSet, List<String> columnLabels) throws SQLException{
        List<PoGridFieldModel> poGridFieldModelList =new ArrayList<>();

        for (int i = 0; i < columnLabels.size(); i++)
        {
            PoGridFieldModel poGridFieldModel = new PoGridFieldModel();
            if(columnLabels.get(i).equals("asinid")){
                poGridFieldModel.setColumnLabel(columnLabels.get(i));
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equals("lastorderedondate")){
                poGridFieldModel.setColumnLabel("Date");
                poGridFieldModel.setColumnValue(resultSet.getString(columnLabels.get(i)));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("rejectedpopercentage")){
                poGridFieldModel.setColumnLabel("Rejected PO %");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getDouble(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("poamountrejected")){
                poGridFieldModel.setColumnLabel("PO $ Rejected");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getDouble(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("priorityasin")){
                poGridFieldModel.setColumnLabel("Priority ASIN");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getBoolean(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("submitted")){
                poGridFieldModel.setColumnLabel("Submitted");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("received")){
                poGridFieldModel.setColumnLabel("Received");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("accepted")){
                poGridFieldModel.setColumnLabel("Accepted");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("shippedunits")){
                poGridFieldModel.setColumnLabel("Units Shipped");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("unhealthyInventory")){
                poGridFieldModel.setColumnLabel("Unhealthy Inventory");
                poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else if(columnLabels.get(i).equalsIgnoreCase("asin_bk")){
                poGridFieldModel.setColumnLabel("Asin");
                poGridFieldModel.setColumnValue(resultSet.getString(columnLabels.get(i)));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            else {
                poGridFieldModel.setColumnLabel(columnLabels.get(i));
                poGridFieldModel.setColumnValue(resultSet.getString(columnLabels.get(i)));
                poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
            }
            poGridFieldModelList.add(poGridFieldModel);
        }
        this.rowValue = poGridFieldModelList;
    }

    public static PoGridModel build(ResultSet resultSet, List<String> columnLabels) throws SQLException{
        return new PoGridModel(resultSet,columnLabels);
    }
    
    public static PoGridModel buildWithoutAsin(ResultSet resultSet, List<String> columnLabels) throws SQLException{
    	
    	PoGridModel poGridModel = new PoGridModel();
    	String segLabel = StringUtils.EMPTY;
    	
    	 List<PoGridFieldModel> poGridFieldModelList =new ArrayList<>();

         for (int i =0 ; i< columnLabels.size();i++)
         {
             PoGridFieldModel poGridFieldModel = new PoGridFieldModel();
             if(columnLabels.get(i).equals("lastorderedondate")){
                 poGridFieldModel.setColumnLabel("Date");
                 poGridFieldModel.setColumnValue(resultSet.getString(columnLabels.get(i)));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equals("segmentation_label")){
            	 segLabel = resultSet.getString(columnLabels.get(i));
            	 continue;
             }
             else if(columnLabels.get(i).equals("segmentation_value")){
                 poGridFieldModel.setColumnLabel(segLabel);
                 poGridFieldModel.setColumnValue(resultSet.getString(columnLabels.get(i)));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("rejectedpopercentage")){
                 poGridFieldModel.setColumnLabel("Rejected PO %");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getDouble(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("poamountrejected")){
                 poGridFieldModel.setColumnLabel("PO $ Rejected");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getDouble(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("priorityasin")){
                 poGridFieldModel.setColumnLabel("Priority ASIN");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getBoolean(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("submitted")){                 
                 poGridFieldModel.setColumnLabel("Submitted");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("received")){                 
                 poGridFieldModel.setColumnLabel("Received");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("accepted")){                 
                 poGridFieldModel.setColumnLabel("Accepted");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("shippedunits")){                 
                 poGridFieldModel.setColumnLabel("Units Shipped");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             else if(columnLabels.get(i).equalsIgnoreCase("unhealthyInventory")){                 
                 poGridFieldModel.setColumnLabel("Unhealthy Inventory");
                 poGridFieldModel.setColumnValue(String.valueOf(resultSet.getLong(columnLabels.get(i))));
                 poGridFieldModel.setColumnValue(resultSet.wasNull()? null : poGridFieldModel.getColumnValue());
             }
             poGridFieldModelList.add(poGridFieldModel);
         }
         poGridModel.rowValue = poGridFieldModelList;
         
         return poGridModel;
    }

    public List<PoGridFieldModel> getRowValue() {
        return rowValue;
    }

    public void setRowValue(List<PoGridFieldModel> rowValue) {
        this.rowValue = rowValue;
    }

    public List<SegmentationDetailFragmentModel> getSegmentationDetailFragments() {
        return segmentationDetailFragments;
    }

    public void setSegmentationDetailFragments(List<SegmentationDetailFragmentModel> segmentationDetailFragments) {
        this.segmentationDetailFragments = segmentationDetailFragments;
    }

}
