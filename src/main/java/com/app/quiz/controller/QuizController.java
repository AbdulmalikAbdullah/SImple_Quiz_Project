package com.app.quiz.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;

import com.app.quiz.service.QuizUserDetailsService;
import com.app.quiz.model.Quiz;
import com.app.quiz.service.QuestionsService;

@Controller
public class QuizController {

	private final QuizUserDetailsService userDetailsService;
	private final QuestionsService questionsService;
	private final AuthenticationManager authenticationManager;

	public QuizController(QuizUserDetailsService userDetailsService,
	                      AuthenticationManager authenticationManager,
	                      QuestionsService questionsService) {
		this.userDetailsService = userDetailsService;
		this.authenticationManager = authenticationManager;
		this.questionsService = questionsService;
	}

	@GetMapping("/home")
	public String homepage(Model model) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String username = authentication.getName();
		model.addAttribute("username", username);

		String role = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.findFirst()
				.orElse("ROLE_USER");

		List<Quiz> quizzes = questionsService.getQuizzesList();
		model.addAttribute("quizzes", quizzes);

		if (role.equals("ROLE_ADMIN")) {
			return "QuizList";
		} else {
			return "Quiz";
		}
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/register")
	public String register() {
		return "register";
	}

	@PostMapping("/register")
	public String registerUser(
			@RequestParam String username,
			@RequestParam String email,
			@RequestParam String password,
			@RequestParam String role
	) {
		try {
			userDetailsService.registerUser(username, email, password, role);
		} catch (Exception e) {
			return "redirect:/register?error";
		}

		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(username, password)
		);

		SecurityContextHolder.getContext().setAuthentication(authentication);

		return "redirect:/login?success";
	}

	@GetMapping("/addQuiz")
	public String showAddQuizForm(Model model) {
		model.addAttribute("quiz", new Quiz());
		return "addQuiz";
	}

	@PostMapping("/addQuiz")
	public String addQuiz(
			@RequestParam String questionText,
			@RequestParam String optionsText,
			@RequestParam String correctAnswer,
			Model model,
			Authentication authentication) {

		String role = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.findFirst()
				.orElse("ROLE_USER");

		if (role.equals("ROLE_ADMIN")) {

			ArrayList<String> options = new ArrayList<>();
			for (String option : optionsText.split("\n")) {
				String trimmed = option.trim();
				if (!trimmed.isEmpty()) {
					options.add(trimmed);
				}
			}

			Quiz quiz = new Quiz();
			quiz.setId(questionsService.getNextId());
			quiz.setQuestionText(questionText);
			quiz.setOptions(options);
			quiz.setCorrectAnswer(correctAnswer);

			questionsService.addQuiz(quiz);

			return "redirect:/home";
		} else {
			return "redirect:/addQuiz?error";
		}
	}

	@GetMapping("/editQuiz/{id}")
	public String showEditQuizForm(@PathVariable("id") int id, Model model) {
		Quiz quiz = questionsService.getQuizById(id);
		model.addAttribute("quiz", quiz);
		return "editQuiz";
	}

	@PostMapping("/editQuiz")
	public String editQuestion(
			@RequestParam int id,
			@RequestParam String questionText,
			@RequestParam String optionsText,
			@RequestParam String correctAnswer,
			Model model,
			Authentication authentication) {

		String role = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.findFirst()
				.orElse("ROLE_USER");

		if (role.equals("ROLE_ADMIN")) {

			ArrayList<String> options = new ArrayList<>();
			for (String option : optionsText.split("\n")) {
				String trimmed = option.trim();
				if (!trimmed.isEmpty()) {
					options.add(trimmed);
				}
			}

			Quiz quiz = new Quiz();
			quiz.setId(id);
			quiz.setQuestionText(questionText);
			quiz.setOptions(options);
			quiz.setCorrectAnswer(correctAnswer);

			questionsService.editQuiz(quiz);

			return "redirect:/home";
		} else {
			return "redirect:/home";
		}
	}

	@GetMapping("/deleteQuiz/{id}")
	public String deleteQuiz(@PathVariable("id") int id) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String role = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.findFirst()
				.orElse("ROLE_USER");

		if (role.equals("ROLE_ADMIN")) {
			questionsService.deleteQuiz(id);
		}

		return "redirect:/home";
	}

	@PostMapping("/submitQuiz")
	public String evaluateQuiz(@RequestParam Map<String, String> allParams, Model model) {

		int correctAnswers = 0;
		List<String> userAnswers = new ArrayList<>();
		List<Quiz> quizzes = questionsService.getQuizzesList();

		for (int i = 0; i < quizzes.size(); i++) {
			String userAnswer = allParams.get("answer" + i);
			userAnswers.add(userAnswer);

			if (userAnswer != null &&
					userAnswer.equals(quizzes.get(i).getCorrectAnswer())) {
				correctAnswers++;
			}
		}

		model.addAttribute("quizzes", quizzes);
		model.addAttribute("userAnswers", userAnswers);
		model.addAttribute("correctAnswers", correctAnswers);
		model.addAttribute("totalQuestions", quizzes.size());

		return "result";
	}
}