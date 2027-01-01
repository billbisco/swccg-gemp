package com.gempukku.swccgo.cards.set2.light;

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

public class Card_2_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bowcaster", "2_77");
                    put("chewie", "2_3");
                    put("rebel", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("bubo", "6_138");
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
    public void BowcasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bowcaster").getBlueprint();

        assertEquals("Bowcaster", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOWCASTER);
        }});
    }

    @Test
    public void BowcasterDeployCostIsSevenMinusPowerButAtLeastOne() {
        var scn = GetScenario();
        var bowcaster = scn.GetLSCard("bowcaster");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: Chewbacca's power 6; test2: opponent's warriors are no targets
        scn.MoveCardsToLocation(lsSite, chewie, vader);
        scn.MoveCardsToLSHand(bowcaster);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bowcaster);
        assertFalse(scn.LSHasCardChoiceAvailable(vader)); //test2
        scn.LSChooseCard(chewie);
        scn.PassAllResponses();
        assertEquals(chewie, bowcaster.getAttachedTo());
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void BowcasterCostsFourToDeployOnWarriorOfPowerThree() {
        var scn = GetScenario();
        var bowcaster = scn.GetLSCard("bowcaster");
        var han = scn.GetLSCard("han");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, han);
        scn.MoveCardsToLSHand(bowcaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(bowcaster);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(han, bowcaster.getAttachedTo());
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void BowcasterAddsOneToDestinyAgainstCharacterAndCostsForceToFire() {
        var scn = GetScenario();
        var bowcaster = scn.GetLSCard("bowcaster");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: 6 + 1 is more than Vader's defense value of 6; test2: Han fires for 7 - 3
        scn.MoveCardsToLocation(lsSite, han, vader);
        scn.AttachCardsTo(han, bowcaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(vader.isHit()); //test1
        assertEquals(force - 4, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void BowcasterMissesWhenDestinyPlusOneOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var bowcaster = scn.GetLSCard("bowcaster");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, chewie, vader);
        scn.AttachCardsTo(chewie, bowcaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertFalse(vader.isHit());
    }

    @Test
    public void BowcasterAddsTwoToDestinyAgainstCreature() {
        var scn = GetScenario();
        var bowcaster = scn.GetLSCard("bowcaster");
        var chewie = scn.GetLSCard("chewie");
        var bubo = scn.GetDSCard("bubo");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: 4 + 2 is more than Bubo's defense value of 5
        scn.MoveCardsToLocation(dsSite, chewie);
        scn.AttachCardsTo(chewie, bowcaster);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(dsSite, bubo);
        scn.PassDeployActions();
        scn.PassAllResponses();
        scn.LSUseCardAction(dsSite, "Initiate attack on creature");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(bowcaster, "Fire");
        scn.LSChooseCard(bubo);
        scn.PassAllResponses();
        assertEquals(5, scn.GetDefense(bubo));
        assertTrue(bubo.isHit()); //test1
    }
}
