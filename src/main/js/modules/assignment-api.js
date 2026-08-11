function jsonHeaders(csrf) {
    return {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
        [csrf.header]: csrf.token
    }
}

export function fetchAssignments(missionId) {
    return fetch(`/api/missions/${missionId}/assignments`, {
        headers: { Accept: 'application/json' }
    })
}

export function createAssignment(missionId, assignment, csrf) {
    return fetch(`/api/missions/${missionId}/assignments`, {
        method: 'POST',
        headers: jsonHeaders(csrf),
        body: JSON.stringify(assignment)
    })
}

export function changeAssignment(missionId, assignmentId, assignment, csrf) {
    return fetch(`/api/missions/${missionId}/assignments/${assignmentId}`, {
        method: 'PATCH',
        headers: {
            ...jsonHeaders(csrf),
            'Content-Type': 'application/merge-patch+json'
        },
        body: JSON.stringify(assignment)
    })
}

export function removeAssignment(missionId, assignmentId, csrf) {
    return fetch(`/api/missions/${missionId}/assignments/${assignmentId}`, {
        method: 'DELETE',
        headers: {
            Accept: 'application/json',
            [csrf.header]: csrf.token
        }
    })
}
