package com.cubesofttech.dao;

import java.util.List;
import java.util.Map;

public interface InternReviewDAO {

	List<Map<String, Object>> findPublished() throws Exception;
}
