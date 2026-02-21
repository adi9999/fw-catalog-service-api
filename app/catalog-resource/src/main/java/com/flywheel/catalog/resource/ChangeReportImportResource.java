/**
 * 
 */
package com.flywheel.catalog.resource;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(ChangeReportResource.RESOURCE_PATH)
public class ChangeReportImportResource {
	public static final String RESOURCE_PATH = ChangeReportResource.RESOURCE_PATH + "/summary";
	
	/**
	 * Imports bulk status
	 * 
	 * @param file
	 * @param content
	 * @param request
	 * @return
	 * @throws IOException
	 */
//	@RequestMapping(value = "/import", method = RequestMethod.POST)
//	public WebAsyncTask<UploadedFileResourceModel> importSummaryStatus(@RequestParam("file") MultipartFile file,
//			@RequestParam("content") String content, @RequestAttribute("USER_ID") String userId,
//			@RequestHeader("Authentication") String authToken) throws IOException {
//
//		ObjectMapper objectMapper = new ObjectMapper();
//		ChangeReportSummaryResourceModel summaryRM = objectMapper.readValue(content, ChangeReportSummaryResourceModel.class);
//		
//		Callable<UploadedFileResourceModel> callable = () -> {
//
//			InputStream inputStream = file.getInputStream();
//			String fileUrl = service.importKeywords(bulkKeywordAddRM.getApiCampaignIds(), bulkKeywordAddRM.getFilter(),
//					inputStream, minBid, maxBid, Long.valueOf(userId));
//			if (StringUtils.contains(fileUrl, "duplicates")) {
//				return new UploadedFileResourceModel(fileUrl, DUPLICATES_MESSAGE);
//			} else if (StringUtils.contains(fileUrl, "errors")) {
//				return new UploadedFileResourceModel(fileUrl, ERRORS_MESSAGE);
//			} else {
//				return new UploadedFileResourceModel(fileUrl);
//			}
//		};
//
//		ConcurrentTaskExecutor executor = new ConcurrentTaskExecutor(Executors.newFixedThreadPool(1));
//		return new WebAsyncTask<UploadedFileResourceModel>(30 * 60000L, executor, callable);
//	}

}
