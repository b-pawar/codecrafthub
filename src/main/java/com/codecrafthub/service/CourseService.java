package com.codecrafthub.service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.codecrafthub.exception.CourseNotFoundException;
import com.codecrafthub.model.Course;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

/**
 * CourseService.java — The "brain" of the application.
 *
 * This layer sits between the Controller (HTTP layer) and the file system. It
 * handles all business logic: - Reading / writing courses.json - Generating IDs
 * - Validating input data - Applying updates
 *
 * @Service — marks this class as a Spring-managed bean. Spring will
 *          automatically create one instance and inject it wherever needed.
 */
@Service
public class CourseService {

	// Logger — prints messages to the console for debugging
	private static final Logger log = LoggerFactory.getLogger(CourseService.class);

	// ---------------------------------------------------------------
	// Dependencies injected by Spring
	// ---------------------------------------------------------------

	/**
	 * ObjectMapper — Jackson's main class for converting between Java objects and
	 * JSON strings/files.
	 *
	 * We inject the one configured in CodeCraftHubApplication (with JavaTimeModule
	 * registered so LocalDate/LocalDateTime work).
	 */
	private final ObjectMapper objectMapper;

	/**
	 * The file path for courses.json. Value comes from application.properties:
	 * app.courses.file-path=src/main/resources/data/courses.json
	 *
	 * @Value — Spring reads this property and injects it as a String.
	 */
	@Value("${app.courses.file-path}")
	private String filePath;

	// Constructor injection (preferred over @Autowired on fields)
	public CourseService(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	// ---------------------------------------------------------------
	// Startup check — runs once when the app starts
	// ---------------------------------------------------------------

	/**
	 * @PostConstruct — Spring calls this method automatically after the bean is
	 *                fully initialized (dependencies injected).
	 *
	 *                We use it to ensure courses.json exists on disk. If it doesn't
	 *                exist yet, we create it with an empty array [].
	 */
	@PostConstruct
	public void initDataFile() {
		File file = new File(filePath);

		// Create parent directories (e.g. src/main/resources/data/) if missing
		if (!file.getParentFile().exists()) {
			boolean dirsCreated = file.getParentFile().mkdirs();
			if (dirsCreated) {
				log.info("Created directory: {}", file.getParent());
			}
		}

		// Create the JSON file with an empty array if it doesn't exist
		if (!file.exists()) {
			try {
				objectMapper.writeValue(file, new ArrayList<>());
				log.info("Created new courses.json at: {}", filePath);
			} catch (IOException e) {
				throw new RuntimeException("Failed to create courses.json: " + e.getMessage(), e);
			}
		} else {
			log.info("courses.json found at: {}", filePath);
		}
	}

	// ---------------------------------------------------------------
	// Private helpers — file read / write
	// ---------------------------------------------------------------

	/**
	 * Reads all courses from the JSON file into a Java List.
	 *
	 * TypeReference<List<Course>>() — tells Jackson what type to deserialize into.
	 * Without this, Jackson wouldn't know the generic type at runtime (Java type
	 * erasure).
	 */
	private List<Course> readAll() throws IOException {
		File file = new File(filePath);
		return objectMapper.readValue(file, new TypeReference<List<Course>>() {
		});
	}

	/**
	 * Writes the entire list of courses back to the JSON file.
	 * writerWithDefaultPrettyPrinter() — formats the JSON with indentation so it's
	 * human-readable.
	 */
	private void writeAll(List<Course> courses) throws IOException {
		File file = new File(filePath);
		objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, courses);
	}

	/**
	 * Generates the next available ID. Finds the current maximum ID in the list and
	 * adds 1. Returns 1 if the list is empty.
	 */
	private Long generateNextId(List<Course> courses) {
		return courses.stream().mapToLong(Course::getId).max().orElse(0L) + 1;
	}

	// ---------------------------------------------------------------
	// Input Validation
	// ---------------------------------------------------------------

	/**
	 * Validates all required fields on a course before creating or updating. Throws
	 * IllegalArgumentException with a descriptive message if invalid.
	 *
	 * The GlobalExceptionHandler catches this and returns HTTP 400.
	 */
	private void validateCourse(Course course) {
		// Check required String fields are not null or blank
		if (course.getName() == null || course.getName().isBlank()) {
			throw new IllegalArgumentException("Field 'name' is required and cannot be empty.");
		}
		if (course.getDescription() == null || course.getDescription().isBlank()) {
			throw new IllegalArgumentException("Field 'description' is required and cannot be empty.");
		}
		if (course.getTargetDate() == null) {
			throw new IllegalArgumentException(
					"Field 'target_date' is required. Use format: YYYY-MM-DD (e.g. \"2026-09-01\").");
		}
		if (course.getStatus() == null || course.getStatus().isBlank()) {
			throw new IllegalArgumentException("Field 'status' is required. Must be one of: " + Course.VALID_STATUSES);
		}

		// Check status is one of the three accepted values (case-sensitive)
		if (!Course.VALID_STATUSES.contains(course.getStatus())) {
			throw new IllegalArgumentException("Invalid status: \"" + course.getStatus() + "\". "
					+ "Allowed values are: " + Course.VALID_STATUSES);
		}
	}

	private void validateUpdateCourse(Course course) {

		// Check status is one of the three accepted values (case-sensitive)
		if (StringUtils.hasText(course.getStatus()) && !Course.VALID_STATUSES.contains(course.getStatus())) {
			throw new IllegalArgumentException("Invalid status: \"" + course.getStatus() + "\". "
					+ "Allowed values are: " + Course.VALID_STATUSES);
		}
	}

	// ---------------------------------------------------------------
	// CRUD Operations
	// ---------------------------------------------------------------

	/**
	 * GET all courses. Returns every course stored in courses.json as a list.
	 */
	public List<Course> getAllCourses() throws IOException {
		log.info("Fetching all courses");
		return readAll();
	}

	/**
	 * GET one course by ID. Throws CourseNotFoundException (→ HTTP 404) if not
	 * found.
	 */
	public Course getCourseById(Long id) throws IOException {
		log.info("Fetching course with ID: {}", id);

		return readAll().stream().filter(c -> c.getId().equals(id)).findFirst()
				.orElseThrow(() -> new CourseNotFoundException(id));
	}

	/**
	 * POST — Create a new course.
	 *
	 * Steps: 1. Validate input fields. 2. Read current list from file. 3. Assign
	 * auto-generated ID and timestamp. 4. Add to list and write back to file. 5.
	 * Return the saved course (now with id + created_at).
	 */
	public Course createCourse(Course incoming) throws IOException {
		log.info("Creating new course: {}", incoming.getName());

		// Step 1 — Validate
		validateCourse(incoming);

		// Step 2 — Load current data
		List<Course> courses = readAll();

		// Step 3 — Assign system-generated fields
		incoming.setId(generateNextId(courses));
		incoming.setCreatedAt(LocalDateTime.now());

		// Step 4 — Save
		courses.add(incoming);
		writeAll(courses);

		log.info("Course created with ID: {}", incoming.getId());
		return incoming;
	}

	/**
	 * PUT — Update an existing course by ID.
	 *
	 * Only updates fields that are provided in the request body. Preserves id and
	 * created_at from the original course.
	 *
	 * Steps: 1. Find the existing course (throws 404 if not found). 2. Validate
	 * incoming fields. 3. Apply changes to the existing course object. 4. Write the
	 * updated list back to file.
	 */
	public Course updateCourse(Long id, Course request) throws IOException {
		log.info("Updating course with ID: {}", id);

		// Step 1 — Load and find
		List<Course> courses = readAll();
		Course existing = courses.stream().filter(c -> c.getId().equals(id)).findFirst()
				.orElseThrow(() -> new CourseNotFoundException(id));

		// Step 2 — Validate the incoming update data
		validateUpdateCourse(request);

		// Step 3 — Apply updates (preserve id and created_at)
		// Only update fields that are explicitly provided in the request body
		if (request.getStatus() != null && !request.getStatus().isBlank()) {
			existing.setStatus(request.getStatus());
		}
		if (request.getName() != null && !request.getName().isBlank()) {
			existing.setName(request.getName());
		}
		if (request.getDescription() != null && !request.getDescription().isBlank()) {
			existing.setDescription(request.getDescription());
		}
		if (request.getTargetDate() != null) {
			existing.setTargetDate(request.getTargetDate());
		}
		// Note: id and createdAt are NOT updated

		// Step 4 — Write updated list back to file
		writeAll(courses);

		log.info("Course updated: {}", existing);
		return existing;
	}

	/**
	 * DELETE — Remove a course by ID.
	 *
	 * Throws CourseNotFoundException (→ HTTP 404) if the ID doesn't exist.
	 */
	public void deleteCourse(Long id) throws IOException {
		log.info("Deleting course with ID: {}", id);

		List<Course> courses = readAll();

		// Check the course exists before attempting removal
		boolean exists = courses.stream().anyMatch(c -> c.getId().equals(id));
		if (!exists) {
			throw new CourseNotFoundException(id);
		}

		// Remove it and save
		List<Course> updated = courses.stream().filter(c -> !c.getId().equals(id)).collect(Collectors.toList());
		writeAll(updated);

		log.info("Course with ID {} deleted.", id);
	}
}
