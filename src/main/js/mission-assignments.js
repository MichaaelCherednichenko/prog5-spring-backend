import '../scss/mission-assignments.scss'
import { changeAssignment, createAssignment, fetchAssignments, removeAssignment } from './modules/assignment-api.js'
import { showMessage } from './modules/messages.js'

const assignmentSection = document.querySelector('#mission-assignments')
const assignmentList = document.querySelector('#assignment-list')
const assignmentMessage = document.querySelector('#assignment-message')
const assignmentForm = document.querySelector('#assignment-form')
const astronautInput = document.querySelector('#assignment-astronaut')
const roleInput = document.querySelector('#assignment-role')
const positionInput = document.querySelector('#assignment-position')
const missionId = assignmentSection.dataset.missionId
const currentUsername = document.querySelector('#current-username').textContent
const isAdmin = document.querySelector('#admin-marker') !== null
const csrf = {
    token: document.querySelector('meta[name=\'_csrf\']').content,
    header: document.querySelector('meta[name=\'_csrf_header\']').content
}

loadAssignments()
assignmentForm.addEventListener('submit', addAssignment)

async function loadAssignments() {
    try {
        const response = await fetchAssignments(missionId)
        if (response.status !== 200) {
            showMessage(assignmentMessage, 'Could not load the assigned astronauts.')
            return
        }

        showAssignments(await response.json())
    } catch {
        showMessage(assignmentMessage, 'Could not connect to the server.')
    }
}

function showAssignments(assignments) {
    assignmentList.replaceChildren()
    for (const assignment of assignments) {
        assignmentList.appendChild(createAssignmentItem(assignment))
    }
    showEmptyMessageIfNeeded()
}

function createAssignmentItem(assignment) {
    const item = document.createElement('li')
    item.classList.add('border', 'border-2', 'border-black', 'rounded-4', 'p-2', 'mb-2')

    const astronautLink = document.createElement('a')
    astronautLink.href = `/astronauts/${assignment.astronautId}`
    astronautLink.textContent = assignment.astronautName
    astronautLink.classList.add('d-block', 'mb-2')

    const owner = document.createElement('small')
    owner.classList.add('d-block', 'text-muted', 'mb-2')
    owner.textContent = `Managed by ${assignment.ownerUsername}`

    const roleSelect = createRoleSelect(assignment.role)
    const position = document.createElement('input')
    position.type = 'number'
    position.min = '1'
    position.value = assignment.crewPosition
    position.classList.add('form-control', 'form-control-sm', 'mb-2')

    const canManage = isAdmin || assignment.ownerUsername === currentUsername
    if (!canManage) {
        roleSelect.disabled = true
        position.disabled = true
        item.append(astronautLink, owner, roleSelect, position)
        return item
    }

    const saveButton = document.createElement('button')
    saveButton.type = 'button'
    saveButton.textContent = 'Save'
    saveButton.classList.add('btn', 'btn-sm', 'btn-outline-primary', 'me-1')
    saveButton.addEventListener(
        'click',
        () => updateAssignment(assignment.id, roleSelect.value, Number(position.value))
    )

    const deleteButton = document.createElement('button')
    deleteButton.type = 'button'
    deleteButton.classList.add('btn', 'btn-sm', 'btn-outline-danger')
    deleteButton.innerHTML = '<i class="bi bi-trash"></i> Remove'
    deleteButton.addEventListener('click', () => deleteAssignment(assignment.id, item))

    const buttonRow = document.createElement('div')
    buttonRow.classList.add('d-flex', 'gap-2')
    buttonRow.append(saveButton, deleteButton)
    item.append(astronautLink, owner, roleSelect, position, buttonRow)
    return item
}

function createRoleSelect(selectedRole) {
    const select = roleInput.cloneNode(true)
    select.removeAttribute('id')
    select.value = selectedRole
    select.classList.add('mb-2')
    return select
}

async function addAssignment(event) {
    event.preventDefault()
    const response = await createAssignment(missionId, {
        astronautId: Number(astronautInput.value),
        role: roleInput.value,
        crewPosition: Number(positionInput.value)
    }, csrf)

    if (response.status === 201) {
        assignmentList.appendChild(createAssignmentItem(await response.json()))
        assignmentForm.reset()
        showMessage(assignmentMessage, '')
    } else if (response.status === 409) {
        showMessage(assignmentMessage, 'That astronaut is already assigned to this mission.')
    } else {
        showMessage(assignmentMessage, 'Could not add the assignment.')
    }
}

async function updateAssignment(assignmentId, role, crewPosition) {
    const response = await changeAssignment(missionId, assignmentId, { role, crewPosition }, csrf)
    showMessage(
        assignmentMessage,
        response.status === 200
            ? 'Assignment updated.'
            : 'Could not update the assignment.'
    )
}

async function deleteAssignment(assignmentId, item) {
    try {
        const response = await removeAssignment(missionId, assignmentId, csrf)
        if (response.status === 204) {
            item.remove()
            showEmptyMessageIfNeeded()
        } else {
            showMessage(assignmentMessage, 'Could not remove the assignment.')
        }
    } catch {
        showMessage(assignmentMessage, 'Could not connect to the server.')
    }
}

function showEmptyMessageIfNeeded() {
    showMessage(assignmentMessage, assignmentList.children.length === 0 ? 'No astronauts assigned.' : '')
}
