package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kabe", "1_14");
                    put("rebel", "1_28");
                    put("ownRifle", "1_153");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("belt", "1_207");
                }},
                20,
                20,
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
    public void KabeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kabe").getBlueprint();

        assertEquals("Kabe", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.THIEF);
        }});
    }

    @Test
    public void KabeStealsWeaponWhenDestinyIsLessThanItsDestiny() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: destiny 2 is less than 3; test2: transferred for free
        scn.MoveCardsToLocation(lsSite, kabe, rebel, trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(kabe, "Steal");
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        assertEquals(kabe, rifle.getAttachedTo()); //test1
        assertTrue(rifle.isStolen()); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(kabe, "Transfer");
        scn.LSChooseCard(rifle);
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(rebel, rifle.getAttachedTo()); //test2
        assertEquals(force, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void KabeDoesNotStealWhenDestinyEqualsItsDestiny() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, kabe, trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(kabe, "Steal");
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        assertEquals(trooper, rifle.getAttachedTo());
        assertFalse(rifle.isStolen());
    }

    @Test
    public void KabeStealsDevice() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var trooper = scn.GetDSCard("trooper");
        var belt = scn.GetDSCard("belt");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, kabe, trooper);
        scn.AttachCardsTo(trooper, belt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(kabe, "Steal");
        scn.LSChooseCard(belt);
        scn.PassAllResponses();
        assertEquals(kabe, belt.getAttachedTo());
    }

    @Test
    public void KabeMayNotTargetYourOwnWeapon() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var rebel = scn.GetLSCard("rebel");
        var ownRifle = scn.GetLSCard("ownRifle");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, kabe, rebel, trooper);
        scn.AttachCardsTo(rebel, ownRifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(kabe, "Steal"));
    }
}
