import { animate } from 'animejs'
import dayjs from 'dayjs'
import Joi from 'joi'
import '../scss/add-astronaut.scss'

const form = document.querySelector('#add-astronaut-form')
const birthDateInput = form.querySelector('[name=\'birthDate\']')
const agePreview = document.querySelector('#astronaut-age-preview')

const astronautSchema = Joi.object({
    fullName: Joi.string().trim().min(3).max(100).required(),
    birthDate: Joi.date().max('now').required(),
    missionsCompleted: Joi.number().integer().min(0).required(),
    salary: Joi.number().min(0).required(),
    specialization: Joi.string().valid('PILOT', 'ENGINEER', 'SCIENTIST', 'COMMANDER', 'DOCTOR').required(),
    active: Joi.boolean().required()
})

animate(form, {
    opacity: [ 0, 1 ],
    translateY: [ 18, 0 ],
    duration: 500,
    ease: 'outQuad'
})

birthDateInput.addEventListener('change', showAgePreview)
form.addEventListener('submit', validateForm)

function showAgePreview() {
    if (!birthDateInput.value) {
        agePreview.textContent = ''
        return
    }

    const age = dayjs().diff(dayjs(birthDateInput.value), 'year')
    agePreview.textContent = age >= 0 ? `Current age: ${age}` : 'Birth date must be in the past.'
}

function validateForm(event) {
    clearClientValidation()
    const formValues = {
        fullName: form.querySelector('[name=\'fullName\']').value,
        birthDate: birthDateInput.value,
        missionsCompleted: Number(form.querySelector('[name=\'missionsCompleted\']').value),
        salary: Number(form.querySelector('[name=\'salary\']').value),
        specialization: form.querySelector('[name=\'specialization\']').value,
        active: form.querySelector('[name=\'active\'][type=\'checkbox\']').checked
    }
    const { error } = astronautSchema.validate(formValues, { abortEarly: false })
    if (!error) {
        return
    }

    event.preventDefault()
    for (const detail of error.details) {
        showFieldError(detail.path[0], detail.message)
    }
    animate(form, {
        translateX: [ -8, 8, -6, 6, 0 ],
        duration: 350,
        ease: 'inOutQuad'
    })
}

function showFieldError(fieldName, message) {
    const input = form.querySelector(`[name='${fieldName}']`)
    if (!input || input.classList.contains('is-invalid')) {
        return
    }

    input.classList.add('is-invalid')
    const feedback = document.createElement('div')
    feedback.classList.add('invalid-feedback', 'client-validation-feedback')
    feedback.textContent = message
    input.insertAdjacentElement('afterend', feedback)
}

function clearClientValidation() {
    form.querySelectorAll('.client-validation-feedback').forEach(element => element.remove())
    form.querySelectorAll('.is-invalid').forEach(element => element.classList.remove('is-invalid'))
}
