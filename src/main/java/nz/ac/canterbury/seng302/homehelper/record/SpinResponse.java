package nz.ac.canterbury.seng302.homehelper.record;

/**
 * A sealed interface so that the /SPIN post request controller method can return either a successful spin outcome
 * or a spin error outcome.
 */
public sealed interface SpinResponse permits SpinOutcomeResponse, SpinErrorResponse {
}
