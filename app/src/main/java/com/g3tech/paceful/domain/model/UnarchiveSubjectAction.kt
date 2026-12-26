package com.g3tech.paceful.domain.model

/** What to do with the (still archived) subject of a study that is being unarchived. */
enum class UnarchiveSubjectAction {
    /** Leave the subject as it is. */
    NONE,

    /** Unarchive only the subject row, without bringing its other studies back. */
    UNARCHIVE_SUBJECT,

    /** Drop the link between the study and its subject. */
    DETACH,
}
