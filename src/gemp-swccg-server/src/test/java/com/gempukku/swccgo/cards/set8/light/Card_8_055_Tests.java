package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I Have A Really Bad Feeling About This */
public class Card_8_055_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_55"); // I Have A Really Bad Feeling About This
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IHaveAReallyBadFeelingAboutThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I Have A Really Bad Feeling About This", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** This player initiates a battle between Luke (power 3, ability 4) and Vader (power 6), with or without a stormtrooper (power 1); Han and Leia are in hand. */
    private VirtualTableScenario GetBattleScenario(boolean darkInitiates, boolean withTrooper) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (withTrooper)
            scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetLSCard("xwing"));
        if (darkInitiates)
            scn.SkipToDSTurn(Phase.BATTLE);
        else
            scn.SkipToLSTurn(Phase.BATTLE);
        if (darkInitiates)
            scn.DSInitiateBattle(site);
        else
            scn.LSInitiateBattle(site);
        return scn;
    }

    @Test
    public void IHaveAReallyBadFeelingAboutThisDeploysACharacterForFreeWhenDestinyIsLessThanAbility() {
        var scn = GetBattleScenario(true, true);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("han")));
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void IHaveAReallyBadFeelingAboutThisFailsWhenDestinyEqualsAbility() {
        var scn = GetBattleScenario(true, true);
        scn.PrepareLSDestiny(4);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInZone(Zone.HAND, scn.GetLSCard("han"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void IHaveAReallyBadFeelingAboutThisFailsWhenTheDestinyDrawFails() {
        var scn = GetBattleScenario(true, true);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInZone(Zone.HAND, scn.GetLSCard("han"));
    }

    @Test
    public void IHaveAReallyBadFeelingAboutThisRequiresMoreThanDoubleYourPower() {
        var scn = GetBattleScenario(true, false); // 6 is not more than 2 x 3
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInZone(Zone.HAND, scn.GetLSCard("card"));
    }

    @Test
    public void IHaveAReallyBadFeelingAboutThisMayNotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetBattleScenario(false, true);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInZone(Zone.HAND, scn.GetLSCard("card"));
    }

    @Test
    public void IHaveAReallyBadFeelingAboutThisTargetsOnlyYourHighestAbilityCharacterInTheBattle() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSCard("leia"), scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSFiller(1)));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
    }
}
