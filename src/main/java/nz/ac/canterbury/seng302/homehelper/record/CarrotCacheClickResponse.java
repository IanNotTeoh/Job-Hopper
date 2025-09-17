package nz.ac.canterbury.seng302.homehelper.record;

public sealed interface CarrotCacheClickResponse permits ActiveClickResponse ,
        TerminalClickResponse,ErrorClickResponse{
}
