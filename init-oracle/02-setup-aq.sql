-- Connect as MYAPPUSER
-- Create queue table and queue for real-time notifications
BEGIN
    -- Create queue table
    DBMS_AQADM.CREATE_QUEUE_TABLE(
        queue_table => 'REALTIME_MSG_QUEUE_TABLE',
        queue_payload_type => 'SYS.AQ$_JMS_TEXT_MESSAGE',
        multiple_consumers => false
    );

    -- Create queue
    DBMS_AQADM.CREATE_QUEUE(
        queue_name => 'REALTIME_MSG_QUEUE',
        queue_table => 'REALTIME_MSG_QUEUE_TABLE'
    );

    -- Start the queue
    DBMS_AQADM.START_QUEUE(
        queue_name => 'REALTIME_MSG_QUEUE'
    );
END;
/

-- Create trigger for real_time_messages table
CREATE OR REPLACE TRIGGER real_time_messages_aq_trigger
    AFTER INSERT OR UPDATE OR DELETE ON real_time_messages
    FOR EACH ROW
DECLARE
enqueue_options DBMS_AQ.ENQUEUE_OPTIONS_T;
    message_properties DBMS_AQ.MESSAGE_PROPERTIES_T;
    message_handle RAW(16);
    message SYS.AQ$_JMS_TEXT_MESSAGE;
    message_text VARCHAR2(4000);
BEGIN
    -- Create JSON message
    message_text := '{' ||
        '"operation": "' ||
        CASE
            WHEN INSERTING THEN 'INSERT'
            WHEN UPDATING THEN 'UPDATE'
            WHEN DELETING THEN 'DELETE'
END || '",' ||
        '"id": ' ||
        CASE
            WHEN INSERTING OR UPDATING THEN TO_CHAR(:NEW.id)
            WHEN DELETING THEN TO_CHAR(:OLD.id)
END || ',' ||
        '"tableName": "real_time_messages"' ||
        CASE
            WHEN INSERTING OR UPDATING THEN
                ', "title": "' || REPLACE(:NEW.title, '"', '\"') || '"' ||
                ', "description": "' || REPLACE(:NEW.description, '"', '\"') || '"' ||
                ', "category": "' || :NEW.category || '"' ||
                ', "priority": "' || :NEW.priority || '"' ||
                ', "timestamp": "' || TO_CHAR(:NEW.timestamp, 'YYYY-MM-DD"T"HH24:MI:SS') || '"'
            WHEN DELETING THEN
                ', "title": "' || REPLACE(:OLD.title, '"', '\"') || '"' ||
                ', "description": "' || REPLACE(:OLD.description, '"', '\"') || '"' ||
                ', "category": "' || :OLD.category || '"' ||
                ', "priority": "' || :OLD.priority || '"' ||
                ', "timestamp": "' || TO_CHAR(:OLD.timestamp, 'YYYY-MM-DD"T"HH24:MI:SS') || '"'
END ||
    '}';

    message := SYS.AQ$_JMS_TEXT_MESSAGE.construct;
    message.set_text(message_text);

    -- Enqueue the message
    DBMS_AQ.ENQUEUE(
        queue_name => 'REALTIME_MSG_QUEUE',
        enqueue_options => enqueue_options,
        message_properties => message_properties,
        payload => message,
        msgid => message_handle
    );

COMMIT;
END;
/