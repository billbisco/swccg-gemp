package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jawa Blaster */
public class Card_2_159_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "2_159"); // Jawa Blaster
                    put("jawa", "1_182"); // Jawa
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JawaBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jawa Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
            add(Keyword.JAWA_WEAPON);
        }});
    }

    @Test
    public void JawaBlasterDeploysOnlyOnYourJawa() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("stormtrooper")));
        scn.DSChooseCard(scn.GetDSCard("jawa"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("jawa"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"), scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("jawa"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void JawaBlasterHitsIfDestinyMinusOneIsMoreThanDefenseValue() {
        var scn = GetFired(3);
        assertTrue(scn.GetLSCard("trooper").isHit());
        scn = GetFired(2);
        assertFalse(scn.GetLSCard("trooper").isHit());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("jawa"), scn.GetDSCard("card")));
    }

    @Test
    public void JawaBlasterExplodesWithCharacterFiringItIfDestinyIsZero() {
        var scn = GetFired(0);
        scn.DSChooseCard(scn.GetDSCard("jawa"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("trooper").isHit());
        assertFalse(scn.IsAttachedTo(scn.GetDSCard("jawa"), scn.GetDSCard("card")));
        assertNotAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"));
    }
}
