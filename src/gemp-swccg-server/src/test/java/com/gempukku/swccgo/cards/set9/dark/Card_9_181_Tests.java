package com.gempukku.swccgo.cards.set9.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** SFS L-s7.2 TIE Cannon */
public class Card_9_181_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("card", "9_181"); // SFS L-s7.2 TIE Cannon
                    put("tieln", "1_304"); // TIE Fighter
                    put("advanced", "1_303"); // TIE Advanced x1
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("cannon2", "9_181"); // SFS L-s7.2 TIE Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SFSLS72TIECannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("SFS L-s7.2 TIE Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void SFSLS72TIECannonDeploysFreeOnTieLnAndForTwoForceOnOtherTies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("tieln"), scn.GetDSCard("advanced"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("cannon2"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("tieln"), scn.GetDSCard("advanced")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
        scn.DSChooseCard(scn.GetDSCard("tieln"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tieln"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("cannon2"));
        scn.DSChooseCard(scn.GetDSCard("advanced"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("advanced"), scn.GetDSCard("cannon2")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** The TIE fires at a Corellian Corvette (armor 4) with the given destiny. */
    private VirtualTableScenario Fire(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("tieln"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard("tieln"), scn.GetDSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void SFSLS72TIECannonHitsWhenDestinyIsGreaterThanDefenseValue() {
        var scn = Fire(5);
        assertTrue(scn.GetLSCard("corvette").isHit());
    }

    @Test
    public void SFSLS72TIECannonMissesWhenDestinyEqualsDefenseValue() {
        var scn = Fire(4);
        assertFalse(scn.GetLSCard("corvette").isHit());
    }
}
