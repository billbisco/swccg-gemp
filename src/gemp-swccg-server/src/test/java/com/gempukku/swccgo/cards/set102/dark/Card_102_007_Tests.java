package com.gempukku.swccgo.cards.set102.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_102_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("eriadu", "102_7");
                    put("tarkin", "1_179");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("destroyer", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EriaduStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("eriadu").getBlueprint();

        assertEquals("Eriadu", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JEDI_PACK, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("eriadu")));
        assertEquals(1, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EriaduTarkinDeploysFreeHere() {
        var scn = GetScenario();
        var eriadu = scn.GetDSCard("eriadu");
        var tarkin = scn.GetDSCard("tarkin");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(eriadu);
        scn.MoveCardsToLocation(eriadu, destroyer);
        scn.MoveCardsToDSHand(tarkin);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tarkin);
        scn.DSChooseCard(destroyer);
        scn.DSChoose("Passenger");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(destroyer, tarkin));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void EriaduImperialsOfAbilityMoreThanTwoAreForfeitPlusTwoWhileDarkSideControls() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var eriadu = scn.GetDSCard("eriadu");
        var tarkin = scn.GetDSCard("tarkin");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var destroyer = scn.GetDSCard("destroyer");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eriadu);
        scn.MoveCardsToLocation(dsSite, tarkin, vader, trooper);
        assertEquals(6, scn.GetForfeit(tarkin));
        scn.MoveCardsToLocation(eriadu, destroyer);
        assertEquals(8, scn.GetForfeit(tarkin));
        assertEquals(10, scn.GetForfeit(vader));
        assertEquals(2, scn.GetForfeit(trooper));
        scn.MoveCardsToLocation(eriadu, xwing);
        assertEquals(6, scn.GetForfeit(tarkin));
    }

    @Test
    public void EriaduLightSideForceDrainIsPlusOneIfLightSideControls() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var eriadu = scn.GetDSCard("eriadu");

        scn.StartGame();
        scn.MoveLocationToTable(eriadu);
        scn.MoveCardsToLocation(eriadu, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(eriadu);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }
}
