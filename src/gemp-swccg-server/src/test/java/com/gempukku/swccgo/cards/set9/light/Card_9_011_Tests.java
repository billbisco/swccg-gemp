package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_9_011_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("midge", "9_11");
					put("blaster", "1_152");
					put("rifle", "1_153");
					put("atgar", "3_72");
					put("eg4", "3_8");
					put("trooper", "1_28");
					put("scout", "10_10");
					put("weakscout", "3_16");
					put("ewok", "8_12");
					put("forest", "8_72");
					put("bunker", "8_70");
					put("back", "8_69");
					put("perimeter", "3_56");
				}},
				new HashMap<>() {{
					put("target", "6_109");
					put("atst", "3_156");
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
	public void CorporalMidgeStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("midge").getBlueprint();
		assertEquals("Corporal Midge", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		assertEquals(2, card.getDeployCost(), scn.epsilon);
		assertEquals(2, card.getPower(), scn.epsilon);
		assertEquals(2, card.getAbility(), scn.epsilon);
		assertEquals(3, card.getForfeit(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.REBEL);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.REBEL);
			add(Icon.DEATH_STAR_II);
			add(Icon.WARRIOR);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.SCOUT);
		}});
		assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
	}

	private boolean Hits(String weapon, boolean withNonScout, int destiny) {
		//the target has defense value 4
		var scn = GetScenario();
		var site = scn.GetLSStartingLocation();
		var midge = scn.GetLSCard("midge");
		var target = scn.GetDSCard("target");
		scn.StartGame();
		scn.MoveCardsToLocation(site, midge, target);
		if (withNonScout) scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"));
		scn.AttachCardsTo(midge, scn.GetLSCard(weapon));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(4);
		scn.SkipToPhase(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();
		scn.LSUseCardAction(scn.GetLSCard(weapon));
		scn.LSChooseCard(target);
		scn.PrepareLSDestiny(destiny);
		scn.PassAllResponses();
		return target.isHit();
	}

	@Test
	public void CorporalMidgeAddsOneToHisCharacterWeaponDestiny() {
		//Blaster: destiny > 4
		assertTrue(Hits("blaster", false, 4));
		assertFalse(Hits("blaster", false, 3));
	}

	@Test
	public void CorporalMidgeAddsTwoWithRifleWhenOnlyScoutsProvideAbility() {
		//Blaster Rifle: destiny + 1 > 4
		assertTrue(Hits("rifle", false, 2));
		assertFalse(Hits("rifle", false, 1));
	}

	@Test
	public void CorporalMidgeAddsOneWithRifleWhenAnotherCharacterProvidesAbility() {
		assertTrue(Hits("rifle", true, 3));
		assertFalse(Hits("rifle", true, 2));
	}

	private boolean AtgarCrashesAtSt(int destiny) {
		//Atgar Laser Cannon: destiny + 2 > armor
		var scn = GetScenario();
		var site = scn.GetLSCard("perimeter");
		var atst = scn.GetDSCard("atst");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(site, scn.GetLSCard("midge"), scn.GetLSCard("eg4"), atst);
		scn.MoveCardsToLSHand(scn.GetLSCard("atgar"));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(8);
		scn.SkipToPhase(Phase.DEPLOY);
		scn.LSDeployCard(scn.GetLSCard("atgar"));
		scn.LSChooseCard(site);
		scn.SkipToPhase(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();
		scn.LSUseCardAction(scn.GetLSCard("atgar"));
		if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("midge"))) { scn.LSChooseCard(scn.GetLSCard("midge")); System.out.println("OPT Card_9_011_Tests#2#scn.GetLSCard(~midge~) Y"); } else System.out.println("OPT Card_9_011_Tests#2#scn.GetLSCard(~midge~) N");
		if (scn.LSHasCardChoiceAvailable(atst)) { scn.LSChooseCard(atst); System.out.println("OPT Card_9_011_Tests#3#atst Y"); } else System.out.println("OPT Card_9_011_Tests#3#atst N");
		scn.PrepareLSDestiny(destiny);
		scn.PassAllResponses();
		return atst.isCrashed();
	}

	@Test
	public void CorporalMidgeAddsNothingToArtilleryWeapon() {
		assertTrue(AtgarCrashesAtSt(3));
		assertFalse(AtgarCrashesAtSt(2));
	}

	private int Drain(String site, String character, boolean midgeOnEndor, boolean withEwok) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetLSCard("back"));
		scn.MoveLocationToTable(scn.GetLSCard("forest"));
		scn.MoveLocationToTable(scn.GetLSCard("bunker"));
		scn.MoveCardsToLocation(midgeOnEndor ? scn.GetLSCard("back") : scn.GetLSStartingLocation(), scn.GetLSCard("midge"));
		scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard(character));
		if (withEwok) scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("ewok"));
		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSForceDrainAt(scn.GetLSCard(site));
		scn.PassForceDrainStartResponses();
		return scn.GetForceDrainTotal();
	}

	@Test
	public void CorporalMidgeAddsOneToForceDrainAtExteriorEndorSiteWithScoutOfAbilityMoreThanTwo() {
		//the opponent has 1 icon at Dense Forest
		assertEquals(2, Drain("forest", "scout", true, false));
		//test1: a scout of ability 1; test2: a character who is no scout
		assertEquals(1, Drain("forest", "weakscout", true, false)); //test1
		assertEquals(1, Drain("forest", "trooper", true, false)); //test2
	}

	@Test
	public void CorporalMidgeAddsNothingToForceDrainWithEwokOrAtInteriorSiteOrWhileOffEndor() {
		assertEquals(1, Drain("forest", "scout", true, true));
		assertEquals(1, Drain("forest", "scout", false, false));
		//Bunker is interior: 1 icon and its own +1
		assertEquals(2, Drain("bunker", "scout", true, false));
	}
}
