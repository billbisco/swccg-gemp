package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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

/** Captain Jonus In Scimitar 2 */
public class Card_205_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette
                    put("rebel", "1_28"); // Rebel Trooper
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "205_21"); // Captain Jonus In Scimitar 2
                    put("missiles", "9_177"); // Concussion Missiles
                    put("tatooine", "1_289"); // Tatooine
                    put("trooper", "1_194"); // Stormtrooper
                    put("bomber", "4_173"); // TIE Bomber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaptainJonusInScimitar2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Captain Jonus In Scimitar 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.SCIMITAR_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.TIE_SA);
        }});
    }

    /** The bomber fires Concussion Missiles at a Corellian Corvette (armor 4) with the given destiny. */
    private boolean IsHit(String bomber, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(bomber), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard(bomber), scn.GetDSCard("missiles"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("missiles"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        return scn.GetLSCard("corvette").isHit();
    }

    @Test
    public void CaptainJonusInScimitar2AddsOneToItsMissileWeaponDestinyDraws() {
        int needed = 0;
        while (!IsHit("bomber", needed))
            ++needed;
        assertTrue(IsHit("card", needed - 1));
        assertFalse(IsHit("card", needed - 2));
    }

    /** Dark Side total power in a battle at a Tatooine site with Scimitar 2 at Tatooine. */
    private int GetPowerInBattle(boolean controlled) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("card"));
        if (!controlled)
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetDSTotalPower() - scn.GetPower(scn.GetDSCard("trooper"));
    }

    @Test
    public void CaptainJonusInScimitar2AddsOneToTotalPowerAtRelatedSitesIfAtSystemYouControl() {
        assertEquals(GetPowerInBattle(false) + 1, GetPowerInBattle(true) - 1);
    }
}
