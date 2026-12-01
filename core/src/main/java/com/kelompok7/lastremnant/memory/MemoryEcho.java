package com.kelompok7.lastremnant.memory;

public final class MemoryEcho {
    private final String id;
    private final String objectName;
    private final String spriteKey;
    private final String inspectDialogueId;
    private final String echoDialogueId;
    private final String journalTitle;
    private final String journalText;

    public MemoryEcho(String id, String objectName, String spriteKey, String inspectDialogueId,
                      String echoDialogueId, String journalTitle, String journalText) {
        this.id = id;
        this.objectName = objectName;
        this.spriteKey = spriteKey;
        this.inspectDialogueId = inspectDialogueId;
        this.echoDialogueId = echoDialogueId;
        this.journalTitle = journalTitle;
        this.journalText = journalText;
    }

    public String getId() { return id; }
    public String getObjectName() { return objectName; }
    public String getSpriteKey() { return spriteKey; }

    public String getInspectDialogueId() { return inspectDialogueId; }

    public String getEchoDialogueId() { return echoDialogueId; }
    public String getJournalTitle() { return journalTitle; }
    public String getJournalText() { return journalText; }
}
