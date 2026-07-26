const assignmentSection = document.querySelector("#mission-assignments");
const assignmentList = document.querySelector("#assignment-list");
const assignmentMessage = document.querySelector("#assignment-message");
const missionId = assignmentSection.dataset.missionId;

loadAssignments();

async function loadAssignments() {
    try {
        const response = await fetch(`/api/missions/${missionId}/assignments`, {
            headers: {
                Accept: "application/json"
            }
        });

        if (response.status !== 200) {
            assignmentMessage.textContent = "Could not load the assigned astronauts.";
            return;
        }

        const assignments = await response.json();
        showAssignments(assignments);
    } catch (error) {
        assignmentMessage.textContent = "Could not connect to the server.";
    }
}

function showAssignments(assignments) {
    assignmentList.replaceChildren();

    if (assignments.length === 0) {
        assignmentMessage.textContent = "No astronauts assigned.";
        return;
    }

    assignmentMessage.textContent = "";

    for (const assignment of assignments) {
        assignmentList.appendChild(createAssignmentItem(assignment));
    }
}

function createAssignmentItem(assignment) {
    const item = document.createElement("li");
    item.classList.add("mb-1");

    const astronautLink = document.createElement("a");
    astronautLink.href = `/astronauts/${assignment.astronautId}`;
    astronautLink.textContent = assignment.astronautName;

    const assignmentDetails = document.createElement("span");
    assignmentDetails.textContent = ` — ${assignment.role}, position ${assignment.crewPosition} `;

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.classList.add("btn", "btn-sm", "btn-outline-danger");
    deleteButton.innerHTML = '<i class="bi bi-trash"></i> Remove';
    deleteButton.addEventListener("click", () => deleteAssignment(assignment.id, item));

    item.append(astronautLink, assignmentDetails, deleteButton);
    return item;
}

async function deleteAssignment(assignmentId, item) {
    try {
        const response = await fetch(
            `/api/missions/${missionId}/assignments/${assignmentId}`,
            {
                method: "DELETE",
                headers: {
                    Accept: "application/json"
                }
            }
        );

        if (response.status === 204) {
            item.remove();

            if (assignmentList.children.length === 0) {
                assignmentMessage.textContent = "No astronauts assigned.";
            }
        } else {
            assignmentMessage.textContent = "Could not remove the assignment.";
        }
    } catch (error) {
        assignmentMessage.textContent = "Could not connect to the server.";
    }
}
