import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;

import burp.api.montoya.intruder.PayloadProcessor;

public class Extension implements BurpExtension {
    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("Luhn Payload Processor");

        api.intruder().registerPayloadProcessor(new LuhnPayloadProcessor(api, 1));
        api.intruder().registerPayloadProcessor(new LuhnPayloadProcessor(api, 2));
    }
}