package com.codecrafthub.controller;

import com.codecrafthub.model.Course;
import com.codecrafthub.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * CourseController.java — The HTTP layer of the application.
 *
 * This class receives incoming HTTP requests, delegates work to the
 * CourseService, and returns HTTP responses with the appropriate status codes.
 *
 * It should contain NO business logic — its only job is: "Receive request →
 * Call service → Return response."
 *
 * Annotations explained:
 *
 * @RestController — Marks this as a REST controller. Combines @Controller
 *                 and @ResponseBody so every method return value is
 *                 automatically serialized to JSON (no need to
 *                 add @ResponseBody to each method).
 *
 *                 @RequestMapping("/api/courses") — All endpoints in this
 *                 controller are prefixed with /api/courses.
 *
 * @CrossOrigin — Allows requests from any origin (useful during development if
 *              you later add a frontend like React or Angular).
 */
@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "*")
public class CourseController {

	// ---------------------------------------------------------------
	// Service dependency — injected by Spring via constructor
	// ---------------------------------------------------------------

	private final CourseService courseService;

	/**
	 * Constructor injection — Spring automatically provides the CourseService
	 * instance it manages.
	 */
	public CourseController(CourseService courseService) {
		this.courseService = courseService;
	}

	// ---------------------------------------------------------------
	// Endpoint 1 — GET /api/courses
	// Returns all courses stored in courses.json
	// ---------------------------------------------------------------

	/**
	 * @GetMapping — handles HTTP GET requests to /api/courses
	 *
	 *             Response: 200 OK — list of all courses (empty array [] if none
	 *             exist)
	 */
	@GetMapping
	public ResponseEntity<List<Course>> getAllCourses() throws IOException {
		List<Course> courses = courseService.getAllCourses();
		// ResponseEntity.ok() wraps the result in an HTTP 200 response
		return ResponseEntity.ok(courses);
	}

	// ---------------------------------------------------------------
	// Endpoint 2 — GET /api/courses/{id}
	// Returns a single course by its numeric ID
	// ---------------------------------------------------------------

	/**
	 * @PathVariable — extracts the {id} value from the URL. Example: GET
	 *               /api/courses/3 → id = 3
	 *
	 *               Response: 200 OK — the matching course 404 Not Found — if no
	 *               course has that ID (thrown by service)
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Course> getCourseById(@PathVariable Long id) throws IOException {
		Course course = courseService.getCourseById(id);
		return ResponseEntity.ok(course);
	}

	// ---------------------------------------------------------------
	// Endpoint 3 — POST /api/courses
	// Creates a new course from the JSON body in the request
	// ---------------------------------------------------------------

	/**
	 * @PostMapping — handles HTTP POST requests to /api/courses
	 *
	 * @RequestBody — tells Spring to read the HTTP request body as JSON and
	 *              deserialize it into a Course object automatically.
	 *
	 *              Response: 201 Created — newly created course (with id and
	 *              created_at) 400 Bad Request — if required fields are missing or
	 *              invalid
	 *
	 *              Example request body: { "name": "Spring Boot Basics",
	 *              "description": "Learn REST API development", "target_date":
	 *              "2026-09-01", "status": "Not Started" }
	 */
	@PostMapping
	public ResponseEntity<Course> createCourse(@RequestBody Course course) throws IOException {
		Course created = courseService.createCourse(course);
		// HTTP 201 Created is the correct status for a successful resource creation
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	// ---------------------------------------------------------------
	// Endpoint 4 — PUT /api/courses/{id}
	// Replaces an existing course's data with new values
	// ---------------------------------------------------------------

	/**
	 * @PutMapping — handles HTTP PUT requests to /api/courses/{id}
	 *
	 *             Both @PathVariable (the ID in the URL) and @RequestBody (the new
	 *             course data) are used together.
	 *
	 *             Response: 200 OK — updated course object 400 Bad Request — if
	 *             required fields are missing or invalid 404 Not Found — if no
	 *             course has that ID
	 *
	 *             Example: PUT /api/courses/2 { "name": "Spring Boot Advanced",
	 *             "description": "Deep dive into Spring internals", "target_date":
	 *             "2026-12-01", "status": "In Progress" }
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) throws IOException {

		Course updated = courseService.updateCourse(id, course);
		return ResponseEntity.ok(updated);
	}

	// ---------------------------------------------------------------
	// Endpoint 5 — DELETE /api/courses/{id}
	// Permanently removes a course from the JSON file
	// ---------------------------------------------------------------

	/**
	 * @DeleteMapping — handles HTTP DELETE requests to /api/courses/{id}
	 *
	 *                Response: 204 No Content — success (no body returned, which is
	 *                REST convention) 404 Not Found — if no course has that ID
	 *
	 *                Example: DELETE /api/courses/3
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteCourse(@PathVariable Long id) throws IOException {
		courseService.deleteCourse(id);
		// 204 No Content — the resource was deleted; nothing to return
		return ResponseEntity.noContent().build();
	}
}
