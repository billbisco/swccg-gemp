package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.common.ReleaseOption;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * The effect result that is emitted when a captive is released.
 */
public class ReleaseCaptiveResult extends EffectResult {
    private PhysicalCard _captiveReleased;
    private ReleaseOption _option;
    private PhysicalCard _escort;

    /**
     * Creates an effect result that is emitted when a captive is released.
     * @param performingPlayerId the performing player
     * @param captiveReleased the captive released
     * @param option the releasing option
     */
    public ReleaseCaptiveResult(String performingPlayerId, PhysicalCard captiveReleased, ReleaseOption option) {
        this(performingPlayerId, captiveReleased, option, null);
    }

    /**
     * Creates an effect result that is emitted when a captive is released.
     * @param performingPlayerId the player that performed the action
     * @param captiveReleased the captive released
     * @param option the release option
     * @param escort the escort the captive was released from, or null if not escorted
     */
    public ReleaseCaptiveResult(String performingPlayerId, PhysicalCard captiveReleased, ReleaseOption option, PhysicalCard escort) {
        super(Type.RELEASED, performingPlayerId);
        _captiveReleased = captiveReleased;
        _option = option;
        _escort = escort;
    }

    /**
     * Gets the escort the captive was released from.
     * @return the escort, or null if the captive was not escorted
     */
    public PhysicalCard getEscort() {
        return _escort;
    }

    /**
     * Creates an effect result that is emitted when a captive is released.
     * @param performingPlayerId the performing player
     * @param captiveReleased the captive released
     * @param option the releasing option
     * @param escort the captive's escort until the release, or null if it had none
     */
    public ReleaseCaptiveResult(String performingPlayerId, PhysicalCard captiveReleased, ReleaseOption option, PhysicalCard escort) {
        this(performingPlayerId, captiveReleased, option);
        _escort = escort;
    }

    /**
     * Gets the captive's escort until the release.
     * @return the escort, or null
     */
    public PhysicalCard getEscort() {
        return _escort;
    }

    /**
     * Gets the released captive.
     * @return the released captive
     */
    public PhysicalCard getCaptiveReleased() {
        return _captiveReleased;
    }

    /**
     * Gets the releasing option chosen.
     * @return the releasing option
     */
    public ReleaseOption getOption() {
        return _option;
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return GameUtils.getCardLink(_captiveReleased) + " released";
    }
}
