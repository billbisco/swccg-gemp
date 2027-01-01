package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertTrue;

/** Rescue In The Clouds when each player has a Weather Vane; the rest of the card is in Card_5_067_Tests. */
public class Card_5_067_WeatherVane_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rescue", "5_67");
                    put("vane", "5_30");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("darkvane", "5_127");
                }}
        );
    }

    @Test
    public void RescueInTheCloudsUsedFindsYourCharacterWhenBothPlayersHaveAWeatherVane() {
        var scn = GetScenario();
        var rescue = scn.GetLSCard("rescue");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var darkvane = scn.GetDSCard("darkvane");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(darkvane);
        scn.StackCardsOn(darkvane, trooper);
        scn.MoveCardsToLSSideOfTable(vane);
        scn.StackCardsOn(vane, luke);
        scn.MoveCardsToLSHand(rescue);
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSPlayUsedInterrupt(rescue);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, luke);
        assertTrue(scn.IsStackedOn(darkvane, trooper));
    }
}
