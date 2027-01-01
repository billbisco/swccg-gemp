package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Life Day */
public class Card_223_040_Tests {
    private static final String DEPLOY = "Deploy card from Lost Pile";
    private static final String BATTLE_DESTINY = "Add one battle destiny";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lifeday", "223_40");
                    put("chewie", "2_3");
                    put("bowcaster", "2_77");
                    put("blaster", "1_152");
                    put("tribe", "210_21");
                    put("han", "1_11");
                    put("chirpa", "8_3");
                    put("ewok", "8_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LifeDayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lifeday").getBlueprint();

        assertEquals("Life Day", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LifeDayDeploysBowcasterFromLostPileWithoutReshufflingIt() {
        //test1: only the bowcaster may be deployed
        //test2: the other cards of the Lost Pile keep their order
        var scn = GetScenario();
        var lifeday = scn.GetLSCard("lifeday");
        var chewie = scn.GetLSCard("chewie");
        var bowcaster = scn.GetLSCard("bowcaster");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chewie);
        scn.MoveCardsToLSHand(lifeday);
        scn.EnsureLSForcePile(4);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSCard("blaster"), bowcaster, scn.GetLSCard("ewok"),
                scn.GetLSCard("chirpa"), scn.GetLSFiller(3), scn.GetLSFiller(4));
        scn.SkipToLSTurn(Phase.DEPLOY);
        List<PhysicalCard> others = new ArrayList<>(scn.GetLSLostPile());
        others.remove(bowcaster);
        scn.LSPlayCard(lifeday, DEPLOY);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(bowcaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chewie, bowcaster));
        assertEquals(others, new ArrayList<PhysicalCard>(scn.GetLSLostPile())); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, lifeday);
    }

    @Test
    public void LifeDayTakesEwokOrWookieeOfPowerLessThanSixIntoHand() {
        var scn = GetScenario();
        var lifeday = scn.GetLSCard("lifeday");
        var chirpa = scn.GetLSCard("chirpa");
        scn.StartGame();
        scn.MoveCardsToLSHand(lifeday);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(chirpa, scn.GetLSCard("chewie"), scn.GetLSCard("han"));
        scn.LSPlayCard(lifeday, "into hand from Reserve Deck");
        scn.PassAllResponses();
        assertFalse(scn.LSGetCardChoices().isEmpty());
        scn.LSChooseCard(chirpa);
        scn.PassAllResponses();
        assertInHand(chirpa);
    }

    /** Han and Chewbacca battle Vader; Part Of The Tribe is on Han, or not. */
    private VirtualTableScenario Battle(boolean tribe) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("lifeday"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("chewie"), scn.GetDSCard("vader"));
        if (tribe) scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("tribe"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void LifeDayAddsOneBattleDestinyInBattleAtSameSiteAsPartOfTheTribe() {
        var scn = Battle(true);
        var lifeday = scn.GetLSCard("lifeday");
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(lifeday, BATTLE_DESTINY);
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LifeDayAddsNoBattleDestinyWithoutPartOfTheTribe() {
        var scn = Battle(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("lifeday"), BATTLE_DESTINY));
    }

    private int DestinyWhenDrawn(String... charactersOnTable) {
        var scn = GetScenario();
        var lifeday = scn.GetLSCard("lifeday");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("vader"));
        for (String character : charactersOnTable) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfLSReserveDeck(lifeday);
        scn.LSChooseYes();
        scn.PassAllResponses();
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void LifeDayIsDestinyPlusTwoWhenDrawnWithThreeEwoksOrWookieesOnTable() {
        assertEquals(4 + 2, DestinyWhenDrawn("chewie", "chirpa", "ewok"));
        assertEquals(4, DestinyWhenDrawn("chewie", "chirpa"));
    }
}
