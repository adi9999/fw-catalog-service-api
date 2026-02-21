package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.sov.ManufacturerSovDataModel;
import com.flywheel.catalog.api.model.sov.ManufacturerSovGroupingModel;
import com.flywheel.catalog.api.model.sov.ManufacturerSovModel;
import com.flywheel.catalog.api.model.sov.ManufacturerSovQueryPlacementModel;
import com.flywheel.catalog.api.repository.ManufacturerSovDataRepository;
import com.flywheel.catalog.api.service.ManufacturerSovDataService;
import com.flywheel.commons.filter.ManufacturerSovReportFilter;

@Service
public class ManufacturerSovDataServiceImpl implements ManufacturerSovDataService {

    private final static Logger LOGGER = LoggerFactory.getLogger(ManufacturerSovDataServiceImpl.class);

	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;
	
    @Autowired
    private ManufacturerSovDataRepository manufacturerSovDataRepository;
    
	@Override
	public ManufacturerSovModel getManufacturerSovDataByFilter(
			ManufacturerSovReportFilter manufacturerSovReportFilter) {
		
		return generateManufacturerSovModel(manufacturerSovReportFilter);
	}

	private ManufacturerSovModel generateManufacturerSovModel(ManufacturerSovReportFilter filter) {
		ManufacturerSovModel manufacturerSovModel = new ManufacturerSovModel();
		Map<String, String> manufacturersToColorCodeLookup = new LinkedHashMap<>();

        List<ManufacturerSovDataModel> manufacturerSovDataModels = manufacturerSovDataRepository.getManufacturerSovDataModels(filter);
		
		Map<ManufacturerSovGroupingModel, List<Pair<String, Double>>> manufacturerSovSharesMap = new HashMap<>();

        manufacturerSovDataModels.stream().sorted(Comparator.comparing(ManufacturerSovDataModel::getParsedLocalDate).
                thenComparing(ManufacturerSovDataModel::getKeyword).thenComparing(ManufacturerSovDataModel::getPlacement).
                thenComparing(Comparator.comparing(ManufacturerSovDataModel::getSharePercentage).reversed())).
                collect(Collectors.groupingBy(x -> {
                    return new ManufacturerSovGroupingModel(x.getDate(), x.getKeyword(), x.getPlacement());
                }, LinkedHashMap::new, Collectors.toList())).
                forEach((key, values) -> {
                    Double sumTotal = values.stream().map(ManufacturerSovDataModel::getSharePercentage).
                            reduce(0.0, Double::sum);
                    if(!sumTotal.equals(0.0)) {
                        //We will only be entertaining the manufacturers that are at least 1% of the total share percentage sum
                        List<Pair<String, Double>> manufacturerShares = values.stream().
                                filter(x -> (Math.round((x.getSharePercentage() / sumTotal * 100) * 1.0) / 1.0) >= 1.0).
                                map(x -> {
                                    x.setSharePercentage(Math.round((x.getSharePercentage() / sumTotal * 100) * 1.0) / 1.0);
                                    return Pair.of(x.getManufacturerName(), x.getSharePercentage());
                                }).collect(Collectors.toList());
                        
                        manufacturerSovSharesMap.put(key, manufacturerShares);
                        manufacturerSovModel.getManufacturerSovData().add(ManufacturerSovQueryPlacementModel.buildForManufacturerSov(key.getKeyword(), key.getPlacement()));
                    }
                });
        
        manufacturerSovSharesMap.values()
        .stream().flatMap(Collection::stream)
        	.collect(Collectors.groupingBy(Pair::getKey, Collectors.summingDouble(Pair::getValue))).
        	entrySet().stream().sorted(Collections.reverseOrder(Map.Entry.comparingByValue())).
        	collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new)).
        forEach((key, val) -> manufacturersToColorCodeLookup.putIfAbsent(key, null));
        
        populateManufacturerToColorMap(manufacturersToColorCodeLookup);
        
        populateManufacturerSovModel(manufacturerSovSharesMap, manufacturersToColorCodeLookup, manufacturerSovModel);
        
        manufacturerSovModel.sortByOrderOfQueriesAndPlacements(filter.getKeywords(), filter.getPlacement());
        
        return manufacturerSovModel;
	}

	private void populateManufacturerSovModel(
			Map<ManufacturerSovGroupingModel, List<Pair<String, Double>>> manufacturerSovSharesMap,
			Map<String, String> manufacturersToColorCodeLookup, ManufacturerSovModel manufacturerSovModel) {
		
		List<String> manufacturersList = manufacturerSovSharesMap.values().stream().flatMap(x -> x.stream().map(Pair::getKey)).
                distinct().collect(Collectors.toList());
		
        List<String> dateSeries = manufacturerSovSharesMap.keySet().stream().map(ManufacturerSovGroupingModel::getDate).distinct().
                sorted(Comparator.comparing(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyy-MM-dd")))).
                collect(Collectors.toList());

        dateSeries.forEach(date -> manufacturerSovModel.getManufacturerSovData().forEach(manufactureSovQueryPlacementModel -> {
        	
            List<Pair<String, Double>> manufacturerSharePercentages =  manufacturerSovSharesMap.getOrDefault(new ManufacturerSovGroupingModel(date,
            		manufactureSovQueryPlacementModel.getSearchQuery(), manufactureSovQueryPlacementModel.getPlacement()), new ArrayList<>());
            
            Map<String, Double> hashedManufacturersShares = new HashMap<>();
            
            manufacturerSharePercentages.forEach(manufacturerShare -> hashedManufacturersShares.put(manufacturerShare.getKey(), manufacturerShare.getValue()));

            manufacturersList.forEach(manufacturer -> manufactureSovQueryPlacementModel.addNodeForManufacturerSov
            		(manufacturer, manufacturersToColorCodeLookup.get(manufacturer), hashedManufacturersShares.getOrDefault(manufacturer, null)));
        }));

        manufacturerSovModel.getDateTime().addAll(dateSeries);
        manufacturerSovModel.removeDuplicateNodes();
	}

	@Override
	public String getManufacturerSovDataFileUrl(ManufacturerSovReportFilter filter) {
		String fileUrl = null;
        File csvFile = null;
        String csvFileName = "MANUFACTURER_SOV" + "_" + new Date().getTime() + ".csv";
        String folderName = "/manufacturer_sov_report/export";
        ManufacturerSovReportFilter manufactuereSovFilter = new ManufacturerSovReportFilter(filter);
        AtomicInteger atomicInteger = new AtomicInteger();
        List<ManufacturerSovDataModel> dataModels = new ArrayList<>();

        ManufacturerSovModel manufacturerSovData = generateManufacturerSovModel(manufactuereSovFilter);
        
        manufacturerSovData.getManufacturerSovData().forEach(manufacturerSovQueryPlacementModel -> {
            manufacturerSovQueryPlacementModel.getManufacturerData().forEach(manufacturerSovAsinModel -> {
                if (filter.getManufacturersList() != null && !filter.getManufacturersList().isEmpty()) {
                    if (filter.getManufacturersList().stream().anyMatch(x -> x.equalsIgnoreCase(manufacturerSovAsinModel.getManufacturer()))) {
                        atomicInteger.set(0);
                        manufacturerSovAsinModel.getSharePercentages().forEach(sharePercentage -> {
                            ManufacturerSovDataModel model = new ManufacturerSovDataModel();
                            model.setKeyword(manufacturerSovQueryPlacementModel.getSearchQuery());
                            model.setPlacement(manufacturerSovQueryPlacementModel.getPlacement());
                            model.setManufacturerName(manufacturerSovAsinModel.getManufacturer());
                            model.setSharePercentage(sharePercentage);
                            model.setDate(manufacturerSovData.getDateTime().get(atomicInteger.getAndIncrement()));
                            dataModels.add(model);
                        });
                    }
                }
                else {
                    atomicInteger.set(0);
                    manufacturerSovAsinModel.getSharePercentages().forEach(sharePercentage -> {
                    	ManufacturerSovDataModel model = new ManufacturerSovDataModel();
                        model.setKeyword(manufacturerSovQueryPlacementModel.getSearchQuery());
                        model.setPlacement(manufacturerSovQueryPlacementModel.getPlacement());
                        model.setManufacturerName(manufacturerSovAsinModel.getManufacturer());
                        model.setSharePercentage(sharePercentage);
                        model.setDate(manufacturerSovData.getDateTime().get(atomicInteger.getAndIncrement()));
                        dataModels.add(model);
                    });
                }
            });
        });

        try {
            BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName));

            CSVPrinter csvPrinter = new CSVPrinter(writer,
                    CSVFormat.DEFAULT.withHeader("Date", "Search Query", "Placement", "Manufacturer Name", "Share Percentage"));

            dataModels.forEach(dataModel -> {
                try {
                    csvPrinter.printRecord(dataModel.getDate(), dataModel.getKeyword(),
                            dataModel.getPlacement(), dataModel.getManufacturerName(), dataModel.getSharePercentage() == null ? StringUtils.EMPTY : dataModel.getSharePercentage());
                } catch (IOException e) {
                    LOGGER.error(e.getMessage(), e);
                }
            });

            csvPrinter.flush();
            csvPrinter.close();

            csvFile = new File(csvFileName);

            fileUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);

        } catch (IOException e) {
            LOGGER.error(e.getMessage(), e);
        } finally {
            if (csvFile != null && csvFile.exists()) {
                csvFile.delete();
            }
        }

        return fileUrl;
	}
	
    private void populateManufacturerToColorMap(Map<String, String> manufacturerColorsCodeLookup) {
        List<String> priorityColors = new ArrayList<>(Arrays.asList(
        		"#1f77b4", "#2ca02c", "#7f7f7f", "#8c564b", "#9edae5", "#17becf", "#98df8a",
        		"#9467bd", "#aec7e8", "#bcbd22", "#c5b0d5", "#efa487", "#c49c94", "#d62728",
        		"#dbdb8d", "#e377c2", "#f7b6d2", "#ff7f0e", "#ff9896", "#ffbb78", "#b2bb16",
        		"#a6d16d", "#85bd52", "#93f6d0", "#c199f8", "#2ca392", "#b0555f", "#dc8d65",
        		"#7f6d16", "#729a91", "#456fc7", "#9a4778", "#d8cf34", "#81a522", "#0acb75",
        		"#9c93a3", "#b94e9b", "#317e5d", "#19c2bf", "#f1b220", "#d279e0", "#ae7b26",
        		"#be837d", "#ef401c", "#2c5b36", "#955422", "#e55669", "#c740a3", "#b10819",
        		"#615b34", "#a4c681", "#436bcc"));

        if (manufacturerColorsCodeLookup.size() > priorityColors.size()) {
            int colorsToGenerate = manufacturerColorsCodeLookup.size() - priorityColors.size();
            priorityColors.addAll(generateDistinctColors(colorsToGenerate));
        }

        final AtomicInteger counter = new AtomicInteger(0);
        manufacturerColorsCodeLookup.entrySet().forEach(entry -> entry.setValue(priorityColors.get(counter.getAndIncrement())));
    }

    private List<String> generateDistinctColors(int count) {
        List<String> colors = new ArrayList<>();
        float rand = (float) Math.random();
        final double GOLDEN_RATIO_CONJUGATE = 0.618033988749895;
        final float SATURATION = 0.95f;
        final float VALUE = 0.99f;
        for (int i = 0; i < count; i++) {
            rand += GOLDEN_RATIO_CONJUGATE;
            rand %= 1;
            colors.add(fromHSV(rand, SATURATION, VALUE));
        }
        return colors;
    }

    private String fromHSV(final float hue, final float saturation, final float value) {

        final float normalizedHue = (hue - (float) Math.floor(hue));
        final int h = (int) (normalizedHue * 6);
        final float f = normalizedHue * 6 - h;
        final float p = value * (1 - saturation);
        final float q = value * (1 - f * saturation);
        final float t = value * (1 - (1 - f) * saturation);

        switch (h) {
            case 0:
                return rgbToString(value, t, p);
            case 1:
                return rgbToString(q, value, p);
            case 2:
                return rgbToString(p, value, t);
            case 3:
                return rgbToString(p, q, value);
            case 4:
                return rgbToString(t, p, value);
            case 5:
                return rgbToString(value, p, q);
            default:
                throw new RuntimeException(String.format(
                        "Could not convert from HSV (%f, %f, %f) to RGB",
                        normalizedHue,
                        saturation,
                        value));
        }
    }

    private String rgbToString(float r, float g, float b) {
        int ri = (int)(r * 255 + 0.5);
        int gi = (int)(g * 255 + 0.5);
        int bi = (int)(b * 255 + 0.5);
        return String.format("#%02x%02x%02x", ri, gi, bi);
    }

}
