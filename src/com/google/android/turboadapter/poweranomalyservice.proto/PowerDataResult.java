package com.google.android.turboadapter.poweranomalyservice.proto;

import com.google.protobuf.GeneratedMessageLite;
import com.google.protobuf.Internal;
import com.google.protobuf.MessageLiteOrBuilder;
import com.google.protobuf.Parser;


public final class PowerDataResult extends GeneratedMessageLite implements MessageLiteOrBuilder {
    private static final PowerDataResult DEFAULT_INSTANCE;
    public static final int ERROR_COUNT_FIELD_NUMBER = 1;
    private static volatile Parser PARSER = null;
    public static final int POWER_DATA_FIELD_NUMBER = 2;
    private int bitField0_;
    private int errorCount_;
    private Internal.ProtobufList powerData_ = GeneratedMessageLite.emptyProtobufList();

    private PowerDataResult() {
    }

    
    public void setErrorCount(int i) {
        this.bitField0_ |= 1;
        this.errorCount_ = i;
    }

    public int getPowerDataCount() {
        return this.powerData_.size();
    }

    private void ensurePowerDataIsMutable() {
        Internal.ProtobufList protobufList = this.powerData_;
        if (protobufList.isModifiable()) {
            return;
        }
        this.powerData_ = GeneratedMessageLite.mutableCopy(protobufList);
    }

    
    public void addPowerData(KeyedPowerData keyedPowerData) {
        keyedPowerData.getClass();
        ensurePowerDataIsMutable();
        this.powerData_.add(keyedPowerData);
    }

    public static Builder newBuilder() {
        return (Builder) DEFAULT_INSTANCE.createBuilder();
    }

    public final class Builder extends GeneratedMessageLite.Builder implements MessageLiteOrBuilder {
        private Builder() {
            super(PowerDataResult.DEFAULT_INSTANCE);
        }

        public Builder setErrorCount(int i) {
            copyOnWrite();
            ((PowerDataResult) this.instance).setErrorCount(i);
            return this;
        }

        public Builder addPowerData(KeyedPowerData.Builder builder) {
            copyOnWrite();
            ((PowerDataResult) this.instance).addPowerData((KeyedPowerData) builder.build());
            return this;
        }
    }

    abstract /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke;

        static {
            int[] iArr = new int[GeneratedMessageLite.MethodToInvoke.values().length];
            $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke = iArr;
            try {
                iArr[GeneratedMessageLite.MethodToInvoke.NEW_MUTABLE_INSTANCE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.NEW_BUILDER.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.BUILD_MESSAGE_INFO.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.GET_DEFAULT_INSTANCE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.GET_PARSER.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.GET_MEMOIZED_IS_INITIALIZED.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[GeneratedMessageLite.MethodToInvoke.SET_MEMOIZED_IS_INITIALIZED.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
        }
    }

    @Override // com.google.protobuf.GeneratedMessageLite
    protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke methodToInvoke, Object obj, Object obj2) {
        Parser defaultInstanceBasedParser;
        int i = AnonymousClass1.$SwitchMap$com$google$protobuf$GeneratedMessageLite$MethodToInvoke[methodToInvoke.ordinal()];
        switch (i) {
            case 1:
                return new PowerDataResult();
            case 2:
                return new Builder();
            case 3:
                return GeneratedMessageLite.newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001င\u0000\u0002\u001b", new Object[]{"bitField0_", "errorCount_", "powerData_", KeyedPowerData.class});
            case 4:
                return DEFAULT_INSTANCE;
            case 5:
                Parser parser = PARSER;
                if (parser != null) {
                    return parser;
                }
                synchronized (PowerDataResult.class) {
                    try {
                        defaultInstanceBasedParser = PARSER;
                        if (defaultInstanceBasedParser == null) {
                            defaultInstanceBasedParser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                            PARSER = defaultInstanceBasedParser;
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                    break;
                }
                return defaultInstanceBasedParser;
            case 6:
                return (byte) 1;
            default:
                throw null;
        }
    }

    static {
        PowerDataResult powerDataResult = new PowerDataResult();
        DEFAULT_INSTANCE = powerDataResult;
        GeneratedMessageLite.registerDefaultInstance(PowerDataResult.class, powerDataResult);
    }
}
