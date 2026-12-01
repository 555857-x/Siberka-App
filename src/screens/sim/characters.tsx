// Ilustrasi karakter Skenario D (kurir & ibu), aset dari desain Figma.
import ibu from '../../assets/char-ibu.png'
import kurir from '../../assets/char-kurir.png'

export function Courier() {
  return <img className="quiz__img" src={kurir} alt="Kurir paket" />
}

export function Grandma() {
  return <img className="quiz__img" src={ibu} alt="Ibu" />
}
