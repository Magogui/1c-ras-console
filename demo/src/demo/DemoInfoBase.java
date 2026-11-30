package demo;

import java.util.UUID;

import com._1c.v8.ibis.admin.IInfoBaseInfoShort;

/** Информационная база демонстрационного стенда. */
final class DemoInfoBase implements IInfoBaseInfoShort {

    private final UUID id;
    private String name;
    private String descr;

    DemoInfoBase(UUID id, String name, String descr) {
        this.id = id;
        this.name = name;
        this.descr = descr;
    }

    @Override public UUID getInfoBaseId() { return id; }
    @Override public String getName() { return name; }
    @Override public void setName(String v) { name = v; }
    @Override public String getDescr() { return descr; }
    @Override public void setDescr(String v) { descr = v; }
}
