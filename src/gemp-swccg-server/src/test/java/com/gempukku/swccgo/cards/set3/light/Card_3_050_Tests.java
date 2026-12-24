package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_3_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("attack", "3_50");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("grenade", "3_73");
                    put("jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("tempest", "8_171");
                    put("bike", "8_169");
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
    public void UnderAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("attack").getBlueprint();

        assertEquals("Under Attack", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Luke's side targets Tempest Scout (armor 4). */
    private VirtualTableScenario Attack(boolean grenade, boolean saber, int destiny) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("attack"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, scn.GetDSCard("tempest"), scn.GetDSCard("bike"));
        if (grenade)
        scn.AttachCardsTo(luke, scn.GetLSCard("grenade"));
        if (saber)
        scn.AttachCardsTo(luke, scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("attack"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("bike")));
        scn.LSChooseCard(scn.GetDSCard("tempest"));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        return scn;
    }

    private boolean Lost(VirtualTableScenario scn) {
        return scn.GetDSLostPile().contains(scn.GetDSCard("tempest"));
    }

    @Test
    public void UnderAttackMakesVehicleLostIfDestinyIsMoreThanArmor() {
        assertTrue(Lost(Attack(false, false, 5)));
        assertFalse(Lost(Attack(false, false, 4)));
    }

    @Test
    public void UnderAttackAddsThreeForGrenadeOrLightsaberAndSevenForBoth() {
        //test1: lightsaber, 2 + 3 and 1 + 3
        //test2: grenade, 2 + 3; the grenade is lost too; it stays on a miss
        //test3: both, 0 + 7
        assertTrue(Lost(Attack(false, true, 2))); //test1
        assertFalse(Lost(Attack(false, true, 1)));
        var scn = Attack(true, false, 2);
        assertTrue(Lost(scn)); //test2
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("grenade")));
        scn = Attack(true, false, 1);
        assertFalse(Lost(scn));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("grenade")));
        assertTrue(Lost(Attack(true, true, 0))); //test3
    }

    @Test
    public void UnderAttackNeedsYourWarriorAtSameSiteDuringYourControlPhase() {
        //test1: only a non-warrior there; test2: opponent's control phase
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("attack"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"), scn.GetDSCard("tempest"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("attack"))); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("attack"))); //test2
    }
}
