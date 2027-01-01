package com.gempukku.swccgo.cards.set1.dark;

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

/** Assault Rifle */
public class Card_1_311_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("speeder", "1_150"); // Sandcrawler
                    put("trooperL", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "1_311"); // Assault Rifle
                    put("trooper", "1_194"); // Stormtrooper
                    put("mosep", "2_97"); // Mosep
                    put("lars", "1_294"); // Tatooine: Lars' Moisture Farm
                    put("jungle", "1_298"); // Yavin 4: Jungle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AssaultRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Assault Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void AssaultRifleUsesThreeForceToDeployOnOwnWarriorOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("mosep"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("mosep"), scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    /** The weapon has been fired at a character of ability 4, drawing the given destiny. */
    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("speeder")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void AssaultRifleHitsWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetFired(4);
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void AssaultRifleMissesWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetFired(3);
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void AssaultRifleFiresIntoBattleAtAdjacentSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("lars"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mosep"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("lars"), scn.GetDSCard("trooper"), scn.GetLSCard("trooperL"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(2);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooperL")));
    }

    @Test
    public void AssaultRifleMayNotFireIntoBattleFartherAway() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mosep"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(2);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Fire"));
    }
}
