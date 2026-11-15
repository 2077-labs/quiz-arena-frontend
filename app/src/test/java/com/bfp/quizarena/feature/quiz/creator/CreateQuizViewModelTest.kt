package com.bfp.quizarena.feature.quiz.creator

import com.bfp.quizarena.data.repository.FakeQuizRepository
import com.bfp.quizarena.feature.quiz.model.QuestionType
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse


class CreateQuizViewModelTest {

    private lateinit var viewModel: CreateQuizViewModel

    @Before
    fun setUp() {
        viewModel = CreateQuizViewModel(
            FakeQuizRepository()
        )
    }

    @Test
    fun `save quiz without title returns validation error`() {
        viewModel.onAction(CreateQuizAction.SaveQuiz)

        assertEquals(
            "Enter a quiz title.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `save quiz without question returns validation error`() {
        viewModel.onAction(
            CreateQuizAction.TitleChanged("My quiz")
        )

        viewModel.onAction(
            CreateQuizAction.DescriptionChanged("My description")
        )
        viewModel.onAction(CreateQuizAction.SaveQuiz)

        assertEquals(
            "Add at least one question.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `save quiz with empty question text returns validation error`() {
        viewModel.onAction(
            CreateQuizAction.TitleChanged("My quiz")
        )

        viewModel.onAction(
            CreateQuizAction.DescriptionChanged("My description")
        )

        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        viewModel.onAction(
            CreateQuizAction.SaveQuiz
        )

        assertEquals(
            "Enter the text for question 1.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `save quiz with empty answer text returns validation error`() {
        viewModel.onAction(
            CreateQuizAction.TitleChanged("My quiz")
        )

        viewModel.onAction(
            CreateQuizAction.DescriptionChanged("My description")
        )

        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()

        viewModel.onAction(
            CreateQuizAction.QuestionTextChanged(
                question.id,
                "My question text"
            )
        )
        val firstAnswer = question.options[0]
        val secondAnswer = question.options[1]
        viewModel.onAction(
            CreateQuizAction.AnswerTextChanged(
                question.id,
                firstAnswer.id,
                "Answer 1"
            )
        )

        viewModel.onAction(
            CreateQuizAction.AnswerTextChanged(
                question.id,
                secondAnswer.id,
                ""
            )
        )

        viewModel.onAction(CreateQuizAction.SaveQuiz)

        assertEquals(
            "Enter answer 2 for question 1.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `save single choice quiz without correct answer returns validation error`() {

        viewModel.onAction(
            CreateQuizAction.TitleChanged("My quiz")
        )

        viewModel.onAction(
            CreateQuizAction.DescriptionChanged("My description")
        )

        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()

        viewModel.onAction(
            CreateQuizAction.QuestionTextChanged(
                question.id,
                "My question text"
            )
        )

        val firstAnswer = question.options[0]
        val secondAnswer = question.options[1]

        viewModel.onAction(
            CreateQuizAction.AnswerTextChanged(
                question.id,
                firstAnswer.id,
                "Answer 1"
            )
        )

        viewModel.onAction(
            CreateQuizAction.AnswerTextChanged(
                question.id,
                secondAnswer.id,
                "Answer 2"
            )
        )

        viewModel.onAction(CreateQuizAction.SaveQuiz)

        assertEquals(
            "Question 1 must have exactly one correct answer.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `selecting another correct answer in single choice deselects previous answer`() {
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()

        val firstAnswer = question.options[0]
        val secondAnswer = question.options[1]

        viewModel.onAction(
            CreateQuizAction.AnswerCorrectnessChanged(
                question.id,
                firstAnswer.id,
                true
            )
        )

        viewModel.onAction(
            CreateQuizAction.AnswerCorrectnessChanged(
                question.id,
                secondAnswer.id,
                true
            )
        )

        val updatedQuestion =
            viewModel.uiState.value.quiz.questions.first()

        val updatedFirstAnswer =
            updatedQuestion.options.first {
                it.id == firstAnswer.id
            }

        val updatedSecondAnswer =
            updatedQuestion.options.first {
                it.id == secondAnswer.id
            }

        assertFalse(updatedFirstAnswer.isCorrect)
        assertTrue(updatedSecondAnswer.isCorrect)

    }

    @Test
    fun `save quiz without description returns validation error`() {
        viewModel.onAction(
            CreateQuizAction.TitleChanged("My quiz")
        )

        viewModel.onAction(CreateQuizAction.SaveQuiz)

        assertEquals(
            "Enter a quiz description.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `save multiple choice quiz with only one correct answer returns validation error`() {
        viewModel.onAction(
            CreateQuizAction.TitleChanged("My quiz")
        )
        viewModel.onAction(
            CreateQuizAction.DescriptionChanged("My description")
        )
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.MULTIPLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()
        val firstAnswer = question.options[0]
        val secondAnswer = question.options[1]

        viewModel.onAction(
            CreateQuizAction.QuestionTextChanged(
                question.id,
                "My question"
            )
        )

        viewModel.onAction(
            CreateQuizAction.AnswerTextChanged(
                question.id,
                firstAnswer.id,
                "Answer 1"
            )
        )

        viewModel.onAction(
            CreateQuizAction.AnswerTextChanged(
                question.id,
                secondAnswer.id,
                "Answer 2"
            )
        )

        viewModel.onAction(
            CreateQuizAction.AnswerCorrectnessChanged(
                question.id,
                firstAnswer.id,
                true
            )
        )

        viewModel.onAction(CreateQuizAction.SaveQuiz)

        assertEquals(
            "Question 1 must have at least two correct answers.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `multiple choice allows multiple correct answers`() {
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.MULTIPLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()

        val firstAnswer = question.options[0]
        val secondAnswer = question.options[1]

        viewModel.onAction(
            CreateQuizAction.AnswerCorrectnessChanged(
                question.id,
                firstAnswer.id,
                true
            )
        )

        viewModel.onAction(
            CreateQuizAction.AnswerCorrectnessChanged(
                question.id,
                secondAnswer.id,
                true
            )
        )

        val updatedQuestion =
            viewModel.uiState.value.quiz.questions.first()

        val updatedFirstAnswer =
            updatedQuestion.options.first { it.id == firstAnswer.id }

        val updatedSecondAnswer =
            updatedQuestion.options.first { it.id == secondAnswer.id }

        assertTrue(updatedFirstAnswer.isCorrect)
        assertTrue(updatedSecondAnswer.isCorrect)
    }

    @Test
    fun `adding answer increases options count`() {
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()

        viewModel.onAction(
            CreateQuizAction.AddAnswer(question.id)
        )

        val updatedQuestion =
            viewModel.uiState.value.quiz.questions.first()

        assertEquals(3, updatedQuestion.options.size)
    }

    @Test
    fun `removing answer decreases options count`() {
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()

        viewModel.onAction(
            CreateQuizAction.AddAnswer(question.id)
        )

        val questionWithThreeAnswers =
            viewModel.uiState.value.quiz.questions.first()

        val answerToRemove = questionWithThreeAnswers.options[0]

        viewModel.onAction(
            CreateQuizAction.RemoveAnswer(
                question.id,
                answerToRemove.id
            )
        )

        val updatedQuestion =
            viewModel.uiState.value.quiz.questions.first()

        assertEquals(2, updatedQuestion.options.size)

        assertFalse(
            updatedQuestion.options.any {
                it.id == answerToRemove.id
            }
        )
    }

    @Test
    fun `removing question removes it from quiz`() {
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.MULTIPLE_CHOICE)
        )

        val questions = viewModel.uiState.value.quiz.questions
        val firstQuestion = questions[0]
        val secondQuestion = questions[1]

        viewModel.onAction(
            CreateQuizAction.RemoveQuestion(firstQuestion.id)
        )

        val updatedQuestions =
            viewModel.uiState.value.quiz.questions

        assertEquals(1, updatedQuestions.size)
        assertEquals(secondQuestion.id, updatedQuestions.first().id)
    }

    @Test
    fun `reordering questions changes their order`() {
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.MULTIPLE_CHOICE)
        )

        val questions = viewModel.uiState.value.quiz.questions
        val firstQuestion = questions[0]
        val secondQuestion = questions[1]

        viewModel.onAction(
            CreateQuizAction.ReorderQuestions(
                fromIndex = 0,
                toIndex = 1
            )
        )

        val updatedQuestions =
            viewModel.uiState.value.quiz.questions

        assertEquals(secondQuestion.id, updatedQuestions[0].id)
        assertEquals(firstQuestion.id, updatedQuestions[1].id)
    }
    @Test
    fun `cannot remove answer when only two answers remain`() {
        viewModel.onAction(
            CreateQuizAction.AddQuestion(QuestionType.SINGLE_CHOICE)
        )

        val question = viewModel.uiState.value.quiz.questions.first()
        val answerToRemove = question.options.first()

        viewModel.onAction(
            CreateQuizAction.RemoveAnswer(
                question.id,
                answerToRemove.id
            )
        )

        val updatedQuestion =
            viewModel.uiState.value.quiz.questions.first()

        assertEquals(2, updatedQuestion.options.size)

        assertTrue(
            updatedQuestion.options.any {
                it.id == answerToRemove.id
            }
        )
    }
}