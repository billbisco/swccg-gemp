package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_094_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "12_94");
                    put("luke", "1_19");
                    put("rebelpilot", "1_27");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("walker", "104_5");
                    put("xtie", "1_304");
                    put("bantha", "1_300");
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
    public void NabooBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rifle").getBlueprint();

        assertEquals("Naboo Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void NabooBlasterRifleDeploysOnYourWarriorForOneForce() {
        var scn = GetScenario();
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var rebelpilot = scn.GetLSCard("rebelpilot");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, rebelpilot, vader);
        scn.MoveCardsToLSHand(rifle);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(rifle);
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertTrue(scn.LSHasCardChoicesNotAvailable(rebelpilot, vader));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, rifle));
        assertEquals(1, force - scn.GetLSForcePileCount());
    }

    /** Luke fires at Vader (defense value 6). */
    private void FireAtVader(VirtualTableScenario scn, int destiny) {
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader, walker);
        scn.AttachCardsTo(luke, rifle);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(rifle);
        assertTrue(scn.LSHasCardChoicesAvailable(vader, walker));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(1, force - scn.GetLSForcePileCount());
    }

    @Test
    public void NabooBlasterRifleTargetsCharacterOrVehicleForOneForceAndHitsIfDestinyPlusTwoIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        //test1: 5 + 2 > 6
        FireAtVader(scn, 5);
        assertTrue(vader.isHit()); //test1
    }

    @Test
    public void NabooBlasterRifleMissesIfDestinyPlusTwoIsEqualToDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        FireAtVader(scn, 4);
        assertFalse(vader.isHit());
    }
}
